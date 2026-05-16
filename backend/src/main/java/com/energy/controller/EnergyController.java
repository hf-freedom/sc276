package com.energy.controller;

import com.energy.entity.*;
import com.energy.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class EnergyController {
    @Autowired
    private EnergyService energyService;
    
    @Autowired
    private DeviceService deviceService;
    
    @Autowired
    private TaskAndStrategyService taskAndStrategyService;
    
    @Autowired
    private ScheduledTaskService scheduledTaskService;
    
    @PostMapping("/energy/report")
    public ResponseEntity<EnergyData> reportEnergy(@RequestBody EnergyData data) {
        return ResponseEntity.ok(energyService.reportEnergy(data));
    }
    
    @GetMapping("/energy/aggregated")
    public ResponseEntity<Map<String, Object>> getAggregatedData() {
        return ResponseEntity.ok(energyService.getAggregatedData());
    }
    
    @PostMapping("/devices")
    public ResponseEntity<Device> addDevice(@RequestBody Device device) {
        return ResponseEntity.ok(deviceService.addDevice(device));
    }
    
    @GetMapping("/devices")
    public ResponseEntity<List<Device>> getAllDevices() {
        return ResponseEntity.ok(deviceService.getAllDevices());
    }
    
    @PutMapping("/devices/{id}/status")
    public ResponseEntity<Device> updateDeviceStatus(@PathVariable String id, @RequestParam Device.DeviceStatus status) {
        return ResponseEntity.ok(deviceService.updateDeviceStatus(id, status));
    }
    
    @PostMapping("/peak-valley-rules")
    public ResponseEntity<PeakValleyRule> addPeakValleyRule(@RequestBody PeakValleyRule rule) {
        return ResponseEntity.ok(deviceService.addPeakValleyRule(rule));
    }
    
    @GetMapping("/peak-valley-rules")
    public ResponseEntity<List<PeakValleyRule>> getAllPeakValleyRules() {
        return ResponseEntity.ok(deviceService.getAllPeakValleyRules());
    }
    
    @PostMapping("/area-configs")
    public ResponseEntity<AreaConfig> addAreaConfig(@RequestBody AreaConfig config) {
        return ResponseEntity.ok(deviceService.addAreaConfig(config));
    }
    
    @GetMapping("/area-configs")
    public ResponseEntity<List<AreaConfig>> getAllAreaConfigs() {
        return ResponseEntity.ok(deviceService.getAllAreaConfigs());
    }
    
    @PutMapping("/area-configs/{name}/release")
    public ResponseEntity<Void> releaseAreaLimit(@PathVariable String name) {
        deviceService.releaseAreaLimit(name);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/tasks")
    public ResponseEntity<List<AbnormalTask>> getAllAbnormalTasks() {
        return ResponseEntity.ok(taskAndStrategyService.getAllAbnormalTasks());
    }
    
    @PutMapping("/tasks/{id}/status")
    public ResponseEntity<AbnormalTask> updateTaskStatus(@PathVariable String id, @RequestParam AbnormalTask.TaskStatus status, @RequestParam(required = false) String handler) {
        return ResponseEntity.ok(taskAndStrategyService.updateTaskStatus(id, status, handler));
    }
    
    @GetMapping("/high-risk-events")
    public ResponseEntity<List<HighRiskEvent>> getAllHighRiskEvents() {
        return ResponseEntity.ok(taskAndStrategyService.getAllHighRiskEvents());
    }
    
    @PutMapping("/high-risk-events/{id}/status")
    public ResponseEntity<HighRiskEvent> updateEventStatus(@PathVariable String id, @RequestParam HighRiskEvent.EventStatus status) {
        return ResponseEntity.ok(taskAndStrategyService.updateEventStatus(id, status));
    }
    
    @PostMapping("/strategies")
    public ResponseEntity<EnergySavingStrategy> addStrategy(@RequestBody EnergySavingStrategy strategy) {
        return ResponseEntity.ok(taskAndStrategyService.addStrategy(strategy));
    }
    
    @GetMapping("/strategies")
    public ResponseEntity<List<EnergySavingStrategy>> getAllStrategies() {
        return ResponseEntity.ok(taskAndStrategyService.getAllStrategies());
    }
    
    @PutMapping("/strategies/{id}/activate")
    public ResponseEntity<EnergySavingStrategy> activateStrategy(@PathVariable String id) {
        return ResponseEntity.ok(taskAndStrategyService.activateStrategy(id));
    }
    
    @GetMapping("/strategies/{id}/comparison")
    public ResponseEntity<Map<String, Object>> getStrategyComparison(@PathVariable String id) {
        return ResponseEntity.ok(taskAndStrategyService.getStrategyComparison(id));
    }
    
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        return ResponseEntity.ok(scheduledTaskService.getStatistics());
    }
}
