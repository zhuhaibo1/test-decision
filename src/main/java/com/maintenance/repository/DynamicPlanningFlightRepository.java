package com.maintenance.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.maintenance.entity.DynamicPlanningFlight;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DynamicPlanningFlightRepository extends BaseMapper<DynamicPlanningFlight> {
    void insertList(List<DynamicPlanningFlight> recordList);
}