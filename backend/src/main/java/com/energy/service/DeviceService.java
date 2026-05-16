package com.energy.service;

import com.energy.entity.*;
import com.energy.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class DeviceService {
    @Autowired
    private DataStore dataStore;

    public Device addDevice(Device device) {
        device.id = UUID.randomUUID().toString();
        device.createTime = LocalDateTime.now();
        if (device.status == null) {
            device.status = Device.DeviceStatus.NORMAL;
        }
        dataStore.devices.put(device.id, device);
        return device;
    }

    public List<Device> getAllDevices() {
        return new ArrayList<>(dataStore.devices.values());
    }

    public Device updateDeviceStatus(String deviceId, Device.DeviceStatus status) {
        Device device = dataStore.devices.get(deviceId);
        if (device == null) {
            throw new RuntimeException("设备不存在");
        }
        device.status = status;
        return device;
    }

    public PeakValleyRule addPeakValleyRule(PeakValleyRule rule) {
        rule.id = UUID.randomUUID().toString();
        dataStore.peakValleyRules.put(rule.deviceType, rule);
        return rule;
    }

    public List<PeakValleyRule> getAllPeakValleyRules() {
        return new ArrayList<>(dataStore.peakValleyRules.values());
    }

    public AreaConfig addAreaConfig(AreaConfig config) {
        config.id = UUID.randomUUID().toString();
        config.currentTotalEnergy = 0.0;
        config.isLimited = false;
        dataStore.areaConfigs.put(config.name, config);
        return config;
    }

    public List<AreaConfig> getAllAreaConfigs() {
        return new ArrayList<>(dataStore.areaConfigs.values());
    }

    public void releaseAreaLimit(String areaName) {
        AreaConfig config = dataStore.areaConfigs.get(areaName);
        if (config != null) {
            config.isLimited = false;
            config.currentTotalEnergy = 0.0;
            
            for (Device device : dataStore.devices.values()) {
                if (device.area.equals(areaName) && device.status == Device.DeviceStatus.LIMITED) {
                    device.status = Device.DeviceStatus.NORMAL;
                }
            }
        }
    }
}
