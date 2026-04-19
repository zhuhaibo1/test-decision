package com.maintenance.service.impl;

import com.maintenance.entity.PlanMaintenanceSettings;
import com.maintenance.entity.PlanMaintenanceGenerated;
import com.maintenance.repository.PlanMaintenanceSettingsRepository;
import com.maintenance.repository.PlanMaintenanceGeneratedRepository;
import com.maintenance.service.PlanMaintenanceService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 计划维修服务实现类
 */
@Service
public class PlanMaintenanceServiceImpl implements PlanMaintenanceService {
    
    @Autowired
    private PlanMaintenanceSettingsRepository settingsRepository;
    @Autowired
    private PlanMaintenanceGeneratedRepository generatedRepository;
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> getSettings() {
        PlanMaintenanceSettings settings = settingsRepository.selectById(1);
        if (settings == null) {
            settings = new PlanMaintenanceSettings();
            settings.setId(1L);
            settings.setTaskReleaseAdvanceDays(30);
            settings.setAvgDailyUtilizationH(new BigDecimal("8.0"));
            settings.setAvgDailyUtilizationC(new BigDecimal("1.0"));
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
    public Map<String, Object> saveSettings(PlanMaintenanceSettings settings) {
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
    public Map<String, Object> generatedList(Integer page, Integer size, String aircraftNumber) {
        QueryWrapper<PlanMaintenanceGenerated> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null && !aircraftNumber.isEmpty()) {
            wrapper.eq("aircraft_number", aircraftNumber);
        }
        wrapper.orderByDesc("release_date");
        Page<PlanMaintenanceGenerated> pagination = new Page<>(page, size);
        Page<PlanMaintenanceGenerated> result = generatedRepository.selectPage(pagination, wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("data", result.getRecords());
        map.put("total", result.getTotal());
        return map;
    }
}
