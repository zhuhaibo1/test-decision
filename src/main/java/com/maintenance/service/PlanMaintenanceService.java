package com.maintenance.service;

import com.maintenance.entity.PlanMaintenanceSettings;

import java.util.Map;

/**
 * 计划维修服务接口
 */
public interface PlanMaintenanceService {
    
    /**
     * 获取计划维修设置
     * @return 设置信息
     */
    Map<String, Object> getSettings();
    
    /**
     * 保存计划维修设置
     * @param settings 设置实体
     * @return 操作结果
     */
    Map<String, Object> saveSettings(PlanMaintenanceSettings settings);
    
    /**
     * 分页查询计划维修生成记录
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号（可选）
     * @return 分页数据
     */
    Map<String, Object> generatedList(Integer page, Integer size, String aircraftNumber);
}
