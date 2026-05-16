package com.energy.service;

import com.energy.entity.*;
import com.energy.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class TaskAndStrategyService {
    @Autowired
    private DataStore dataStore;

    public List<AbnormalTask> getAllAbnormalTasks() {
        return new ArrayList<>(dataStore.abnormalTasks.values());
    }

    public AbnormalTask updateTaskStatus(String taskId, AbnormalTask.TaskStatus status, String handler) {
        AbnormalTask task = dataStore.abnormalTasks.get(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        task.status = status;
        if (status == AbnormalTask.TaskStatus.PROCESSING || status == AbnormalTask.TaskStatus.RESOLVED) {
            task.handler = handler;
            task.handleTime = LocalDateTime.now();
        }
        if (status == AbnormalTask.TaskStatus.RESOLVED) {
            dataStore.consecutiveAbnormalCount.put(task.deviceId, 0);
        }
        return task;
    }

    public List<HighRiskEvent> getAllHighRiskEvents() {
        return new ArrayList<>(dataStore.highRiskEvents.values());
    }

    public HighRiskEvent updateEventStatus(String eventId, HighRiskEvent.EventStatus status) {
        HighRiskEvent event = dataStore.highRiskEvents.get(eventId);
        if (event == null) {
            throw new RuntimeException("事件不存在");
        }
        event.status = status;
        return event;
    }

    public EnergySavingStrategy addStrategy(EnergySavingStrategy strategy) {
        strategy.id = UUID.randomUUID().toString();
        strategy.isActive = false;
        strategy.actualSavingPercent = 0.0;
        dataStore.strategies.put(strategy.id, strategy);
        return strategy;
    }

    public List<EnergySavingStrategy> getAllStrategies() {
        return new ArrayList<>(dataStore.strategies.values());
    }

    public EnergySavingStrategy activateStrategy(String strategyId) {
        EnergySavingStrategy strategy = dataStore.strategies.get(strategyId);
        if (strategy == null) {
            throw new RuntimeException("策略不存在");
        }
        
        dataStore.strategies.values().forEach(s -> {
            if (s.isActive) {
                s.isActive = false;
                s.endTime = LocalDateTime.now();
            }
        });
        
        strategy.isActive = true;
        strategy.effectiveTime = LocalDateTime.now();
        dataStore.activeStrategies.put("current", strategyId);
        
        return strategy;
    }

    public Map<String, Object> getStrategyComparison(String strategyId) {
        EnergySavingStrategy strategy = dataStore.strategies.get(strategyId);
        if (strategy == null) {
            throw new RuntimeException("策略不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("strategy", strategy);
        result.put("avgEnergyBefore", strategy.avgEnergyBefore);
        result.put("avgEnergyAfter", strategy.avgEnergyAfter);
        result.put("savingPercent", strategy.actualSavingPercent);
        result.put("expectedSavingPercent", strategy.expectedSavingPercent);
        
        return result;
    }
}
