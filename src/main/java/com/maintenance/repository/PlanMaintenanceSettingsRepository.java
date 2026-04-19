package com.maintenance.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.maintenance.entity.PlanMaintenanceSettings;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PlanMaintenanceSettingsRepository extends BaseMapper<PlanMaintenanceSettings> {
}