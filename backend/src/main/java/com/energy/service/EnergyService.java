package com.energy.service;

import com.energy.entity.*;
import com.energy.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EnergyService {
    @Autowired
    private DataStore dataStore;
    
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public EnergyData reportEnergy(EnergyData data) {
        data.id = UUID.randomUUID().toString();
        data.reportTime = LocalDateTime.now();
        
        Device device = dataStore.devices.get(data.deviceId);
        if (device == null) {
            throw new RuntimeException("设备不存在");
        }
        
        if (device.status == Device.DeviceStatus.MAINTENANCE) {
            return data;
        }
        
        data.deviceName = device.name;
        data.deviceType = device.type;
        data.area = device.area;
        
        String periodType = getPeriodType(device.type);
        data.periodType = periodType;
        
        boolean isAbnormal = checkAbnormal(data, device);
        data.isAbnormal = isAbnormal;
        
        dataStore.energyDataList.add(data);
        
        if (isAbnormal) {
            handleAbnormal(data, device);
        } else {
            dataStore.consecutiveAbnormalCount.put(data.deviceId, 0);
        }
        
        updateAreaEnergy(data.area, data.energy);
        
        return data;
    }

    private String getPeriodType(String deviceType) {
        PeakValleyRule rule = dataStore.peakValleyRules.get(deviceType);
        if (rule == null) {
            return "NORMAL";
        }
        LocalTime now = LocalTime.now();
        LocalTime peakStart = parseTime(rule.peakStartTime);
        LocalTime peakEnd = parseTime(rule.peakEndTime);
        LocalTime valleyStart = parseTime(rule.valleyStartTime);
        LocalTime valleyEnd = parseTime(rule.valleyEndTime);
        
        if (now.isAfter(peakStart) && now.isBefore(peakEnd)) {
            return "PEAK";
        } else if (now.isAfter(valleyStart) && now.isBefore(valleyEnd)) {
            return "VALLEY";
        }
        return "NORMAL";
    }
    
    private LocalTime parseTime(String timeStr) {
        if (timeStr == null || timeStr.isEmpty()) {
            return LocalTime.MIN;
        }
        try {
            return LocalTime.parse(timeStr, TIME_FORMATTER);
        } catch (Exception e) {
            return LocalTime.MIN;
        }
    }

    private boolean checkAbnormal(EnergyData data, Device device) {
        PeakValleyRule rule = dataStore.peakValleyRules.get(device.type);
        double threshold = device.threshold;
        
        if (rule != null) {
            String periodType = data.periodType;
            switch (periodType) {
                case "PEAK":
                    threshold = rule.peakThreshold;
                    break;
                case "VALLEY":
                    threshold = rule.valleyThreshold;
                    break;
                default:
                    threshold = rule.normalThreshold;
            }
        }
        
        return data.energy > threshold;
    }

    private void handleAbnormal(EnergyData data, Device device) {
        String deviceId = data.deviceId;
        int count = dataStore.consecutiveAbnormalCount.getOrDefault(deviceId, 0) + 1;
        dataStore.consecutiveAbnormalCount.put(deviceId, count);
        
        if (count == 1) {
            createAbnormalTask(data, device);
        } else if (count >= 3) {
            escalateToHighRisk(deviceId, device, count);
        } else {
            updateAbnormalTask(deviceId, data);
        }
    }

    private void createAbnormalTask(EnergyData data, Device device) {
        AbnormalTask task = new AbnormalTask();
        task.id = UUID.randomUUID().toString();
        task.deviceId = device.id;
        task.deviceName = device.name;
        task.area = device.area;
        task.description = "设备能耗异常，当前能耗: " + data.energy + "kWh，阈值: " + device.threshold + "kWh";
        task.status = AbnormalTask.TaskStatus.PENDING;
        task.createTime = LocalDateTime.now();
        task.consecutiveAbnormalCount = 1;
        task.abnormalDataIds.add(data.id);
        
        dataStore.abnormalTasks.put(task.id, task);
    }

    private void updateAbnormalTask(String deviceId, EnergyData data) {
        for (AbnormalTask task : dataStore.abnormalTasks.values()) {
            if (task.deviceId.equals(deviceId) && task.status != AbnormalTask.TaskStatus.RESOLVED) {
                task.consecutiveAbnormalCount = task.consecutiveAbnormalCount + 1;
                task.abnormalDataIds.add(data.id);
                task.description = "连续异常" + task.consecutiveAbnormalCount + "次，最新能耗: " + data.energy + "kWh";
                break;
            }
        }
    }

    private void escalateToHighRisk(String deviceId, Device device, int count) {
        AbnormalTask pendingTask = null;
        for (AbnormalTask task : dataStore.abnormalTasks.values()) {
            if (task.deviceId.equals(deviceId) && task.status == AbnormalTask.TaskStatus.PENDING) {
                pendingTask = task;
                task.status = AbnormalTask.TaskStatus.ESCALATED;
                break;
            }
        }
        
        HighRiskEvent event = new HighRiskEvent();
        event.id = UUID.randomUUID().toString();
        event.deviceId = device.id;
        event.deviceName = device.name;
        event.area = device.area;
        event.description = "设备连续" + count + "次能耗异常，已升级为高风险事件";
        event.level = count >= 5 ? HighRiskEvent.EventLevel.CRITICAL : HighRiskEvent.EventLevel.HIGH;
        event.status = HighRiskEvent.EventStatus.ACTIVE;
        event.createTime = LocalDateTime.now();
        
        if (pendingTask != null) {
            event.relatedTaskIds.add(pendingTask.id);
        }
        
        dataStore.highRiskEvents.put(event.id, event);
    }

    private void updateAreaEnergy(String areaName, Double energy) {
        AreaConfig config = dataStore.areaConfigs.get(areaName);
        if (config == null) {
            return;
        }
        
        double newTotal = config.currentTotalEnergy + energy;
        config.currentTotalEnergy = newTotal;
        
        if (newTotal > config.totalEnergyLimit && !config.isLimited) {
            limitNonCriticalDevices(areaName);
            config.isLimited = true;
        }
    }

    private void limitNonCriticalDevices(String areaName) {
        for (Device device : dataStore.devices.values()) {
            if (device.area.equals(areaName) && !device.isCritical && device.status == Device.DeviceStatus.NORMAL) {
                device.status = Device.DeviceStatus.LIMITED;
            }
        }
    }

    public Map<String, Object> getAggregatedData() {
        Map<String, Object> result = new HashMap<>();
        
        Map<String, List<EnergyData>> byArea = dataStore.energyDataList.stream()
            .filter(d -> {
                Device device = dataStore.devices.get(d.deviceId);
                return device == null || device.status != Device.DeviceStatus.MAINTENANCE;
            })
            .collect(Collectors.groupingBy(d -> d.area));
        
        Map<String, Double> areaEnergy = new HashMap<>();
        for (Map.Entry<String, List<EnergyData>> entry : byArea.entrySet()) {
            double total = entry.getValue().stream().mapToDouble(d -> d.energy).sum();
            areaEnergy.put(entry.getKey(), total);
        }
        result.put("byArea", areaEnergy);
        
        Map<String, List<EnergyData>> byType = dataStore.energyDataList.stream()
            .filter(d -> {
                Device device = dataStore.devices.get(d.deviceId);
                return device == null || device.status != Device.DeviceStatus.MAINTENANCE;
            })
            .collect(Collectors.groupingBy(d -> d.deviceType));
        
        Map<String, Double> typeEnergy = new HashMap<>();
        for (Map.Entry<String, List<EnergyData>> entry : byType.entrySet()) {
            double total = entry.getValue().stream().mapToDouble(d -> d.energy).sum();
            typeEnergy.put(entry.getKey(), total);
        }
        result.put("byType", typeEnergy);
        
        return result;
    }
}
