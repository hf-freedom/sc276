package com.energy.config;

import com.energy.entity.*;
import com.energy.service.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    @Autowired
    private DeviceService deviceService;

    @Override
    public void run(String... args) throws Exception {
        AreaConfig area1 = new AreaConfig();
        area1.name = "A区";
        area1.totalEnergyLimit = 1000.0;
        deviceService.addAreaConfig(area1);
        
        AreaConfig area2 = new AreaConfig();
        area2.name = "B区";
        area2.totalEnergyLimit = 800.0;
        deviceService.addAreaConfig(area2);
        
        PeakValleyRule rule1 = new PeakValleyRule();
        rule1.deviceType = "空调";
        rule1.peakStartTime = "09:00";
        rule1.peakEndTime = "17:00";
        rule1.peakThreshold = 100.0;
        rule1.valleyStartTime = "22:00";
        rule1.valleyEndTime = "06:00";
        rule1.valleyThreshold = 30.0;
        rule1.normalThreshold = 60.0;
        deviceService.addPeakValleyRule(rule1);
        
        PeakValleyRule rule2 = new PeakValleyRule();
        rule2.deviceType = "照明";
        rule2.peakStartTime = "08:00";
        rule2.peakEndTime = "22:00";
        rule2.peakThreshold = 50.0;
        rule2.valleyStartTime = "22:00";
        rule2.valleyEndTime = "06:00";
        rule2.valleyThreshold = 10.0;
        rule2.normalThreshold = 25.0;
        deviceService.addPeakValleyRule(rule2);
        
        Device device1 = new Device();
        device1.name = "A区空调1号";
        device1.type = "空调";
        device1.area = "A区";
        device1.threshold = 80.0;
        device1.isCritical = true;
        deviceService.addDevice(device1);
        
        Device device2 = new Device();
        device2.name = "A区照明1号";
        device2.type = "照明";
        device2.area = "A区";
        device2.threshold = 40.0;
        device2.isCritical = false;
        deviceService.addDevice(device2);
        
        Device device3 = new Device();
        device3.name = "B区空调1号";
        device3.type = "空调";
        device3.area = "B区";
        device3.threshold = 70.0;
        device3.isCritical = true;
        deviceService.addDevice(device3);
        
        Device device4 = new Device();
        device4.name = "B区照明1号";
        device4.type = "照明";
        device4.area = "B区";
        device4.threshold = 35.0;
        device4.isCritical = false;
        deviceService.addDevice(device4);
    }
}
