package com.energy.entity;

import java.time.LocalDateTime;

public class EnergySavingStrategy {
    public String id;
    public String name;
    public String description;
    public Boolean isActive;
    public LocalDateTime effectiveTime;
    public LocalDateTime endTime;
    public Double expectedSavingPercent;
    public Double actualSavingPercent;
    public Double avgEnergyBefore;
    public Double avgEnergyAfter;
}
