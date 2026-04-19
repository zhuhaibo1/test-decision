package com.maintenance.service.impl;

import com.maintenance.entity.PlannedMaintenanceTask;
import com.maintenance.entity.PredictedMaintenanceTask;
import com.maintenance.entity.TypeOneNonRoutineTask;
import com.maintenance.entity.TypeTwoNonRoutineTask;
import com.maintenance.repository.PlannedMaintenanceTaskRepository;
import com.maintenance.repository.PredictedMaintenanceTaskRepository;
import com.maintenance.repository.TypeOneNonRoutineTaskRepository;
import com.maintenance.repository.TypeTwoNonRoutineTaskRepository;
import com.maintenance.service.MaintenanceTaskService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 维修任务服务实现类
 */
@Service
public class MaintenanceTaskServiceImpl implements MaintenanceTaskService {
    
    @Autowired
    private PlannedMaintenanceTaskRepository plannedRepo;
    @Autowired
    private PredictedMaintenanceTaskRepository predictedRepo;
    @Autowired
    private TypeOneNonRoutineTaskRepository type1Repo;
    @Autowired
    private TypeTwoNonRoutineTaskRepository type2Repo;
    
    // ==================== 计划维修任务 ====================
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> plannedList(Integer page, Integer size, String aircraftNumber) {
        QueryWrapper<PlannedMaintenanceTask> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null) wrapper.eq("aircraft_number", aircraftNumber);
        wrapper.orderByDesc("deadline_date");
        Page<PlannedMaintenanceTask> result = plannedRepo.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("data", result.getRecords());
        map.put("total", result.getTotal());
        return map;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> savePlanned(PlannedMaintenanceTask task) {
        if (task.getId() == null) {
            task.setCreatedAt(new Date());
        }
        task.setUpdatedAt(new Date());
        if (task.getId() != null) {
            plannedRepo.updateById(task);
        } else {
            plannedRepo.insert(task);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "保存成功");
        return result;
    }
    
    // ==================== 预测维修任务 ====================
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> predictedList(Integer page, Integer size, String aircraftNumber) {
        QueryWrapper<PredictedMaintenanceTask> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null) wrapper.eq("aircraft_number", aircraftNumber);
        wrapper.orderByDesc("csair_release_date");
        Page<PredictedMaintenanceTask> result = predictedRepo.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("data", result.getRecords());
        map.put("total", result.getTotal());
        return map;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> savePredicted(PredictedMaintenanceTask task) {
        if (task.getId() == null) {
            task.setCreatedAt(new Date());
        }
        task.setUpdatedAt(new Date());
        if (task.getId() != null) {
            predictedRepo.updateById(task);
        } else {
            predictedRepo.insert(task);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "保存成功");
        return result;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> deletePredicted(Long id) {
        predictedRepo.deleteById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "删除成功");
        return result;
    }
    
    // ==================== 一类非例行任务 ====================
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> type1List(Integer page, Integer size, String aircraftNumber) {
        QueryWrapper<TypeOneNonRoutineTask> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null) wrapper.eq("aircraft_number", aircraftNumber);
        wrapper.orderByDesc("csair_release_date");
        Page<TypeOneNonRoutineTask> result = type1Repo.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("data", result.getRecords());
        map.put("total", result.getTotal());
        return map;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> saveType1(TypeOneNonRoutineTask task) {
        if (task.getId() == null) {
            task.setCreatedAt(new Date());
        }
        task.setUpdatedAt(new Date());
        if (task.getId() != null) {
            type1Repo.updateById(task);
        } else {
            type1Repo.insert(task);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "保存成功");
        return result;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> deleteType1(Long id) {
        type1Repo.deleteById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "删除成功");
        return result;
    }
    
    // ==================== 二类非例行任务 ====================
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> type2List(Integer page, Integer size, String aircraftNumber) {
        QueryWrapper<TypeTwoNonRoutineTask> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null) wrapper.eq("aircraft_number", aircraftNumber);
        wrapper.orderByDesc("csair_release_date");
        Page<TypeTwoNonRoutineTask> result = type2Repo.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("data", result.getRecords());
        map.put("total", result.getTotal());
        return map;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> saveType2(TypeTwoNonRoutineTask task) {
        if (task.getId() == null) {
            task.setCreatedAt(new Date());
        }
        task.setUpdatedAt(new Date());
        if (task.getId() != null) {
            type2Repo.updateById(task);
        } else {
            type2Repo.insert(task);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "保存成功");
        return result;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> deleteType2(Long id) {
        type2Repo.deleteById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "删除成功");
        return result;
    }
}
