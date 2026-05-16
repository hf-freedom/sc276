package com.energy.service;

import com.energy.entity.*;
import com.energy.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ScheduledTaskService {
    @Autowired
    private DataStore dataStore;

    @Scheduled(cron = "0 0 0 * * ?")
    public void calculateDailyEnergy() {
        doCalculateDailyEnergy();
    }

    public void doCalculateDailyEnergy() {
        LocalDate today = LocalDate.now();
        String dateKey = today.format(DateTimeFormatter.ISO_LOCAL_DATE);

        List<EnergyData> todayData = dataStore.energyDataList.stream()
            .filter(d -> d.reportTime != null && d.reportTime.toLocalDate().equals(today))
            .filter(d -> {
                Device device = dataStore.devices.get(d.deviceId);
                return device == null || device.status != Device.DeviceStatus.MAINTENANCE;
            })
            .collect(Collectors.toList());

        dataStore.dailyStats.put(dateKey, new ArrayList<>(todayData));
        System.out.println("日能耗统计已更新，记录数: " + todayData.size());
    }

    @Scheduled(cron = "0 0 0 * * MON")
    public void calculateWeeklyTrend() {
        doCalculateWeeklyTrend();
    }

    public void doCalculateWeeklyTrend() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime weekAgo = now.minusDays(7);

        Map<String, List<EnergyData>> dailyGrouped = dataStore.energyDataList.stream()
            .filter(d -> d.reportTime != null && d.reportTime.isAfter(weekAgo))
            .filter(d -> {
                Device device = dataStore.devices.get(d.deviceId);
                return device == null || device.status != Device.DeviceStatus.MAINTENANCE;
            })
            .collect(Collectors.groupingBy(d -> 
                d.reportTime.toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE)
            ));

        List<Double> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            String dateKey = now.minusDays(i).toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
            List<EnergyData> dayData = dailyGrouped.getOrDefault(dateKey, new ArrayList<>());
            double total = dayData.stream().mapToDouble(d -> d.energy).sum();
            trend.add(total);
        }

        dataStore.weeklyTrend.put("all", trend);
        System.out.println("周趋势已更新: " + trend);
    }

    @Scheduled(cron = "0 0 1 * * ?")
    public void calculateAbnormalRanking() {
        doCalculateAbnormalRanking();
    }

    public void doCalculateAbnormalRanking() {
        Map<String, Long> abnormalCountByDevice = dataStore.energyDataList.stream()
            .filter(d -> d.isAbnormal != null && d.isAbnormal)
            .filter(d -> {
                Device device = dataStore.devices.get(d.deviceId);
                return device == null || device.status != Device.DeviceStatus.MAINTENANCE;
            })
            .collect(Collectors.groupingBy(d -> d.deviceId, Collectors.counting()));

        List<Map.Entry<String, Long>> sortedEntries = abnormalCountByDevice.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(10)
            .collect(Collectors.toList());

        List<Map<String, Object>> ranking = new ArrayList<>();
        for (Map.Entry<String, Long> entry : sortedEntries) {
            Device device = dataStore.devices.get(entry.getKey());
            if (device != null) {
                Map<String, Object> rankItem = new HashMap<>();
                rankItem.put("deviceId", entry.getKey());
                rankItem.put("deviceName", device.name);
                rankItem.put("area", device.area);
                rankItem.put("abnormalCount", entry.getValue().intValue());
                ranking.add(rankItem);
            }
        }

        dataStore.abnormalRanking.clear();
        dataStore.abnormalRanking.addAll(ranking);
        System.out.println("异常排名已更新，设备数: " + ranking.size());
    }

    @Scheduled(cron = "0 0 */1 * * ?")
    public void calculateStrategyEffect() {
        for (EnergySavingStrategy strategy : dataStore.strategies.values()) {
            if (strategy.isActive && strategy.effectiveTime != null) {
                calculateStrategyEffectiveness(strategy);
            }
        }
    }

    private void calculateStrategyEffectiveness(EnergySavingStrategy strategy) {
        LocalDateTime effectiveTime = strategy.effectiveTime;
        LocalDateTime oneWeekBefore = effectiveTime.minusWeeks(1);
        LocalDateTime now = LocalDateTime.now();

        double beforeEnergy = dataStore.energyDataList.stream()
            .filter(d -> d.reportTime != null && d.reportTime.isAfter(oneWeekBefore) && d.reportTime.isBefore(effectiveTime))
            .filter(d -> {
                Device device = dataStore.devices.get(d.deviceId);
                return device == null || device.status != Device.DeviceStatus.MAINTENANCE;
            })
            .mapToDouble(d -> d.energy)
            .average()
            .orElse(0);

        double afterEnergy = dataStore.energyDataList.stream()
            .filter(d -> d.reportTime != null && d.reportTime.isAfter(effectiveTime) && d.reportTime.isBefore(now))
            .filter(d -> {
                Device device = dataStore.devices.get(d.deviceId);
                return device == null || device.status != Device.DeviceStatus.MAINTENANCE;
            })
            .mapToDouble(d -> d.energy)
            .average()
            .orElse(0);

        strategy.avgEnergyBefore = beforeEnergy;
        strategy.avgEnergyAfter = afterEnergy;

        if (beforeEnergy > 0) {
            double savingPercent = ((beforeEnergy - afterEnergy) / beforeEnergy) * 100;
            strategy.actualSavingPercent = Math.max(0, savingPercent);
        }
    }

    public Map<String, Object> getStatistics() {
        doCalculateDailyEnergy();
        doCalculateWeeklyTrend();
        doCalculateAbnormalRanking();

        Map<String, Object> result = new HashMap<>();
        result.put("dailyStats", dataStore.dailyStats);
        result.put("weeklyTrend", dataStore.weeklyTrend);
        result.put("abnormalRanking", dataStore.abnormalRanking);

        double totalEnergy = dataStore.energyDataList.stream()
            .filter(d -> {
                Device device = dataStore.devices.get(d.deviceId);
                return device == null || device.status != Device.DeviceStatus.MAINTENANCE;
            })
            .mapToDouble(d -> d.energy)
            .sum();

        long abnormalCount = dataStore.energyDataList.stream()
            .filter(d -> d.isAbnormal != null && d.isAbnormal)
            .count();

        long activeTasks = dataStore.abnormalTasks.values().stream()
            .filter(t -> t.status != AbnormalTask.TaskStatus.RESOLVED)
            .count();

        long highRiskEvents = dataStore.highRiskEvents.values().stream()
            .filter(e -> e.status == HighRiskEvent.EventStatus.ACTIVE)
            .count();

        result.put("totalEnergy", totalEnergy);
        result.put("abnormalCount", abnormalCount);
        result.put("activeTasks", activeTasks);
        result.put("highRiskEvents", highRiskEvents);

        return result;
    }
}
