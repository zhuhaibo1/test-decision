package com.maintenance.service.impl;

import com.maintenance.entity.ACheckPlanSettings;
import com.maintenance.entity.ACheckPlanGenerated;
import com.maintenance.repository.ACheckPlanSettingsRepository;
import com.maintenance.repository.ACheckPlanGeneratedRepository;
import com.maintenance.service.ACheckPlanService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * A检计划服务实现类
 */
@Service
public class ACheckPlanServiceImpl implements ACheckPlanService {
    
    @Autowired
    private ACheckPlanSettingsRepository settingsRepository;
    @Autowired
    private ACheckPlanGeneratedRepository generatedRepository;
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> getSettings() {
        ACheckPlanSettings settings = settingsRepository.selectById(1);
        if (settings == null) {
            settings = new ACheckPlanSettings();
            settings.setId(1L);
            settings.setTaskReleaseAdvanceDays(30);
            settings.setAvgDailyFlightHours(new BigDecimal("8.0"));
            settings.setAvgDailyFlightCycles(new BigDecimal("1.0"));
            settings.setACheckInterval(500);
            settings.setSimulationPeriod(365);
            settings.setSimulationYears(1);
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
    public Map<String, Object> saveSettings(ACheckPlanSettings settings) {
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
        QueryWrapper<ACheckPlanGenerated> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null && !aircraftNumber.isEmpty()) {
            wrapper.eq("aircraft_number", aircraftNumber);
        }
        wrapper.orderByDesc("planned_execution_date");
        Page<ACheckPlanGenerated> pagination = new Page<>(page, size);
        Page<ACheckPlanGenerated> result = generatedRepository.selectPage(pagination, wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("data", result.getRecords());
        map.put("total", result.getTotal());
        return map;
    }
}
