package com.maintenance.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.maintenance.entity.PlanMaintenanceGenerated;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PlanMaintenanceGeneratedRepository extends BaseMapper<PlanMaintenanceGenerated> {
}