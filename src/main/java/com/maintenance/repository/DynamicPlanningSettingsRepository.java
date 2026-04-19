package com.maintenance.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.maintenance.entity.DynamicPlanningSettings;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DynamicPlanningSettingsRepository extends BaseMapper<DynamicPlanningSettings> {
}