package com.maintenance.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.maintenance.entity.DynamicPlanningFlight;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DynamicPlanningFlightRepository extends BaseMapper<DynamicPlanningFlight> {
}