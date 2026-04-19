package com.maintenance.controller;

import com.maintenance.entity.PlannedMaintenanceTask;
import com.maintenance.entity.PredictedMaintenanceTask;
import com.maintenance.entity.TypeOneNonRoutineTask;
import com.maintenance.entity.TypeTwoNonRoutineTask;
import com.maintenance.service.MaintenanceTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 维修任务控制器
 */
@RestController
@RequestMapping("/api/maintenance-task")
@CrossOrigin
public class MaintenanceTaskController {
    
    @Autowired
    private MaintenanceTaskService maintenanceTaskService;
    
    // ==================== 计划维修任务 ====================
    
    /**
     * 分页查询计划维修任务列表
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号
     * @return 分页数据
     */
    @GetMapping("/planned/list")
    public Map<String, Object> plannedList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String aircraftNumber) {
        return maintenanceTaskService.plannedList(page, size, aircraftNumber);
    }
    
    /**
     * 保存计划维修任务
     * @param task 任务实体
     * @return 操作结果
     */
    @PostMapping("/planned/save")
    public Map<String, Object> savePlanned(@RequestBody PlannedMaintenanceTask task) {
        return maintenanceTaskService.savePlanned(task);
    }
    
    // ==================== 预测维修任务 ====================
    
    /**
     * 分页查询预测维修任务列表
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号
     * @return 分页数据
     */
    @GetMapping("/predicted/list")
    public Map<String, Object> predictedList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String aircraftNumber) {
        return maintenanceTaskService.predictedList(page, size, aircraftNumber);
    }
    
    /**
     * 保存预测维修任务
     * @param task 任务实体
     * @return 操作结果
     */
    @PostMapping("/predicted/save")
    public Map<String, Object> savePredicted(@RequestBody PredictedMaintenanceTask task) {
        return maintenanceTaskService.savePredicted(task);
    }
    
    /**
     * 删除预测维修任务
     * @param id 记录ID
     * @return 操作结果
     */
    @DeleteMapping("/predicted/delete/{id}")
    public Map<String, Object> deletePredicted(@PathVariable Long id) {
        return maintenanceTaskService.deletePredicted(id);
    }
    
    // ==================== 一类非例行任务 ====================
    
    /**
     * 分页查询一类非例行任务列表
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号
     * @return 分页数据
     */
    @GetMapping("/type1/list")
    public Map<String, Object> type1List(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String aircraftNumber) {
        return maintenanceTaskService.type1List(page, size, aircraftNumber);
    }
    
    /**
     * 保存一类非例行任务
     * @param task 任务实体
     * @return 操作结果
     */
    @PostMapping("/type1/save")
    public Map<String, Object> saveType1(@RequestBody TypeOneNonRoutineTask task) {
        return maintenanceTaskService.saveType1(task);
    }
    
    /**
     * 删除一类非例行任务
     * @param id 记录ID
     * @return 操作结果
     */
    @DeleteMapping("/type1/delete/{id}")
    public Map<String, Object> deleteType1(@PathVariable Long id) {
        return maintenanceTaskService.deleteType1(id);
    }
    
    // ==================== 二类非例行任务 ====================
    
    /**
     * 分页查询二类非例行任务列表
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号
     * @return 分页数据
     */
    @GetMapping("/type2/list")
    public Map<String, Object> type2List(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String aircraftNumber) {
        return maintenanceTaskService.type2List(page, size, aircraftNumber);
    }
    
    /**
     * 保存二类非例行任务
     * @param task 任务实体
     * @return 操作结果
     */
    @PostMapping("/type2/save")
    public Map<String, Object> saveType2(@RequestBody TypeTwoNonRoutineTask task) {
        return maintenanceTaskService.saveType2(task);
    }
    
    /**
     * 删除二类非例行任务
     * @param id 记录ID
     * @return 操作结果
     */
    @DeleteMapping("/type2/delete/{id}")
    public Map<String, Object> deleteType2(@PathVariable Long id) {
        return maintenanceTaskService.deleteType2(id);
    }
}