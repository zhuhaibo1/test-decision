package com.maintenance.service.impl;

import com.maintenance.entity.GanttChartData;
import com.maintenance.entity.MaintenanceSchedule;
import com.maintenance.repository.GanttChartDataRepository;
import com.maintenance.repository.MaintenanceScheduleRepository;
import com.maintenance.service.GanttChartService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 甘特图服务实现类
 */
@Service
public class GanttChartServiceImpl implements GanttChartService {
    
    @Autowired
    private GanttChartDataRepository ganttRepository;
    @Autowired
    private MaintenanceScheduleRepository scheduleRepository;
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> ganttData(String aircraftNumber) {
        QueryWrapper<GanttChartData> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null && !aircraftNumber.isEmpty()) {
            wrapper.eq("aircraft_number", aircraftNumber);
        }
        wrapper.orderByAsc("start_date");
        Map<String, Object> result = new HashMap<>();
        result.put("data", ganttRepository.selectList(wrapper));
        return result;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> scheduleList(Integer page, Integer size, String aircraftNumber) {
        QueryWrapper<MaintenanceSchedule> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null && !aircraftNumber.isEmpty()) {
            wrapper.eq("aircraft_number", aircraftNumber);
        }
        wrapper.orderByDesc("window_start_time");
        Page<MaintenanceSchedule> result = scheduleRepository.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("data", result.getRecords());
        map.put("total", result.getTotal());
        return map;
    }
}
