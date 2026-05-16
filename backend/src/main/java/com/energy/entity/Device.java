package com.energy.entity;

import java.time.LocalDateTime;

public class Device {
    public String id;
    public String name;
    public String type;
    public String area;
    public Double threshold;
    public Boolean isCritical;
    public DeviceStatus status;
    public LocalDateTime createTime;
    public Double powerLimit;
    
    public enum DeviceStatus {
        NORMAL, MAINTENANCE, OFFLINE, LIMITED
    }
}
