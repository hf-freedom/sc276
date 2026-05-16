package com.energy.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HighRiskEvent {
    public String id;
    public String deviceId;
    public String deviceName;
    public String area;
    public String description;
    public EventLevel level;
    public EventStatus status;
    public LocalDateTime createTime;
    public List<String> relatedTaskIds;
    
    public enum EventLevel {
        HIGH, CRITICAL
    }
    
    public enum EventStatus {
        ACTIVE, RESOLVED, CLOSED
    }
    
    public HighRiskEvent() {
        this.relatedTaskIds = new ArrayList<>();
    }
}
