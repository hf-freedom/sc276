package com.energy.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AbnormalTask {
    public String id;
    public String deviceId;
    public String deviceName;
    public String area;
    public String description;
    public TaskStatus status;
    public LocalDateTime createTime;
    public LocalDateTime handleTime;
    public String handler;
    public Integer consecutiveAbnormalCount;
    public List<String> abnormalDataIds;
    
    public enum TaskStatus {
        PENDING, PROCESSING, RESOLVED, ESCALATED
    }
    
    public AbnormalTask() {
        this.abnormalDataIds = new ArrayList<>();
        this.consecutiveAbnormalCount = 0;
    }
}
