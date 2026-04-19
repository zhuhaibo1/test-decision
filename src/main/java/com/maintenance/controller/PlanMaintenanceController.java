package com.maintenance.controller;

import com.maintenance.entity.PlanMaintenanceSettings;
import com.maintenance.service.PlanMaintenanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 计划维修控制器
 */
@RestController
@RequestMapping("/api/plan-maintenance")
@CrossOrigin
public class PlanMaintenanceController {
    
    @Autowired
    private PlanMaintenanceService planMaintenanceService;
    
    /**
     * 获取计划维修设置
     * @return 设置信息
     */
    @GetMapping("/settings")
    public Map<String, Object> getSettings() {
        return planMaintenanceService.getSettings();
    }
    
    /**
     * 保存计划维修设置
     * @param settings 设置实体
     * @return 操作结果
     */
    @PostMapping("/settings/save")
    public Map<String, Object> saveSettings(@RequestBody PlanMaintenanceSettings settings) {
        return planMaintenanceService.saveSettings(settings);
    }
    
    /**
     * 分页查询计划维修生成记录
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号
     * @return 分页数据
     */
    @GetMapping("/generated/list")
    public Map<String, Object> generatedList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String aircraftNumber) {
        return planMaintenanceService.generatedList(page, size, aircraftNumber);
    }
}