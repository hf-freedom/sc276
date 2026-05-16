package com.energy.entity;

import java.time.LocalDateTime;

public class EnergyData {
    public String id;
    public String deviceId;
    public String deviceName;
    public String deviceType;
    public String area;
    public Double energy;
    public Double power;
    public LocalDateTime reportTime;
    public Boolean isAbnormal;
    public String periodType;
}
