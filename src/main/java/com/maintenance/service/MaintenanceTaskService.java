package com.maintenance.service;

import com.maintenance.entity.PlannedMaintenanceTask;
import com.maintenance.entity.PredictedMaintenanceTask;
import com.maintenance.entity.TypeOneNonRoutineTask;
import com.maintenance.entity.TypeTwoNonRoutineTask;

import java.util.Map;

/**
 * 维修任务服务接口
 */
public interface MaintenanceTaskService {
    
    // ==================== 计划维修任务 ====================
    
    /**
     * 分页查询计划维修任务列表
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号（可选）
     * @return 包含数据和总数的Map
     */
    Map<String, Object> plannedList(Integer page, Integer size, String aircraftNumber);
    
    /**
     * 保存计划维修任务
     * @param task 任务实体
     * @return 操作结果
     */
    Map<String, Object> savePlanned(PlannedMaintenanceTask task);
    
    // ==================== 预测维修任务 ====================
    
    /**
     * 分页查询预测维修任务列表
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号（可选）
     * @return 包含数据和总数的Map
     */
    Map<String, Object> predictedList(Integer page, Integer size, String aircraftNumber);
    
    /**
     * 保存预测维修任务
     * @param task 任务实体
     * @return 操作结果
     */
    Map<String, Object> savePredicted(PredictedMaintenanceTask task);
    
    /**
     * 删除预测维修任务
     * @param id 记录ID
     * @return 操作结果
     */
    Map<String, Object> deletePredicted(Long id);
    
    // ==================== 一类非例行任务 ====================
    
    /**
     * 分页查询一类非例行任务列表
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号（可选）
     * @return 包含数据和总数的Map
     */
    Map<String, Object> type1List(Integer page, Integer size, String aircraftNumber);
    
    /**
     * 保存一类非例行任务
     * @param task 任务实体
     * @return 操作结果
     */
    Map<String, Object> saveType1(TypeOneNonRoutineTask task);
    
    /**
     * 删除一类非例行任务
     * @param id 记录ID
     * @return 操作结果
     */
    Map<String, Object> deleteType1(Long id);
    
    // ==================== 二类非例行任务 ====================
    
    /**
     * 分页查询二类非例行任务列表
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号（可选）
     * @return 包含数据和总数的Map
     */
    Map<String, Object> type2List(Integer page, Integer size, String aircraftNumber);
    
    /**
     * 保存二类非例行任务
     * @param task 任务实体
     * @return 操作结果
     */
    Map<String, Object> saveType2(TypeTwoNonRoutineTask task);
    
    /**
     * 删除二类非例行任务
     * @param id 记录ID
     * @return 操作结果
     */
    Map<String, Object> deleteType2(Long id);
}
