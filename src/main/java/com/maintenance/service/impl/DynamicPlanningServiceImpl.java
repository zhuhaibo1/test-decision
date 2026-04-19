package com.maintenance.service.impl;

import com.maintenance.entity.DynamicPlanningSettings;
import com.maintenance.entity.DynamicPlanningFlight;
import com.maintenance.repository.DynamicPlanningSettingsRepository;
import com.maintenance.repository.DynamicPlanningFlightRepository;
import com.maintenance.service.DynamicPlanningService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 动态规划服务实现类
 */
@Service
public class DynamicPlanningServiceImpl implements DynamicPlanningService {
    
    @Autowired
    private DynamicPlanningSettingsRepository settingsRepository;
    @Autowired
    private DynamicPlanningFlightRepository flightRepository;
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> getSettings() {
        DynamicPlanningSettings settings = settingsRepository.selectById(1);
        if (settings == null) {
            settings = new DynamicPlanningSettings();
            settings.setId(1L);
            settings.setArrangeMaintenanceDays(7);
            settings.setMinMaintenanceWindowHours(new BigDecimal("8.0"));
            settings.setTotalTaskHoursPerWindow(new BigDecimal("1.0"));
            settings.setMaxExecutableTasks(10);
            settingsRepository.insert(settings);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("data", settings);
        return result;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> saveSettings(DynamicPlanningSettings settings) {
        settings.setId(1L);
        settings.setUpdatedAt(new Date());
        settingsRepository.updateById(settings);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "保存成功");
        return result;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> flightList(Integer page, Integer size, String aircraftNumber, String flightDate) {
        QueryWrapper<DynamicPlanningFlight> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null && !aircraftNumber.isEmpty()) {
            wrapper.eq("aircraft_number", aircraftNumber);
        }
        if (flightDate != null && !flightDate.isEmpty()) {
            wrapper.ge("flight_date", flightDate).le("flight_date", flightDate + " 23:59:59");
        }
        wrapper.orderByDesc("flight_date");
        Page<DynamicPlanningFlight> result = flightRepository.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("data", result.getRecords());
        map.put("total", result.getTotal());
        return map;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> saveFlight(DynamicPlanningFlight flight) {
        if (flight.getId() == null) {
            flight.setCreatedAt(new Date());
        }
        flight.setUpdatedAt(new Date());
        if (flight.getId() != null) {
            flightRepository.updateById(flight);
        } else {
            flightRepository.insert(flight);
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
    public Map<String, Object> deleteFlight(Long id) {
        flightRepository.deleteById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "删除成功");
        return result;
    }
}
