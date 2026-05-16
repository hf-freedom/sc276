package com.energy.store;

import com.energy.entity.*;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class DataStore {
    public final Map<String, Device> devices = new ConcurrentHashMap<>();
    public final List<EnergyData> energyDataList = new CopyOnWriteArrayList<>();
    public final Map<String, PeakValleyRule> peakValleyRules = new ConcurrentHashMap<>();
    public final Map<String, AbnormalTask> abnormalTasks = new ConcurrentHashMap<>();
    public final Map<String, HighRiskEvent> highRiskEvents = new ConcurrentHashMap<>();
    public final Map<String, AreaConfig> areaConfigs = new ConcurrentHashMap<>();
    public final Map<String, EnergySavingStrategy> strategies = new ConcurrentHashMap<>();
    
    public final Map<String, List<EnergyData>> dailyStats = new ConcurrentHashMap<>();
    public final Map<String, List<Double>> weeklyTrend = new ConcurrentHashMap<>();
    public final List<Map<String, Object>> abnormalRanking = new CopyOnWriteArrayList<>();
    
    public final Map<String, Integer> consecutiveAbnormalCount = new ConcurrentHashMap<>();
    public final Map<String, String> activeStrategies = new ConcurrentHashMap<>();
}
