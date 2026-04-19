package com.maintenance.service.impl;

import com.maintenance.entity.TaskCompletionRecord;
import com.maintenance.repository.TaskCompletionRecordRepository;
import com.maintenance.service.TaskCompletionRecordService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 任务完成记录服务实现类
 */
@Service
public class TaskCompletionRecordServiceImpl implements TaskCompletionRecordService {
    
    @Autowired
    private TaskCompletionRecordRepository repository;
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> list(Integer page, Integer size, String aircraftNumber) {
        QueryWrapper<TaskCompletionRecord> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null && !aircraftNumber.isEmpty()) {
            wrapper.eq("aircraft_number", aircraftNumber);
        }
        wrapper.orderByDesc("deadline_date");
        Page<TaskCompletionRecord> result = repository.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("data", result.getRecords());
        map.put("total", result.getTotal());
        return map;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> update(Long id, TaskCompletionRecord record) {
        record.setId(id);
        record.setUpdatedAt(new Date());
        repository.updateById(record);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "更新成功");
        return result;
    }
}
