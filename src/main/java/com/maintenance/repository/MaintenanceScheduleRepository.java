package com.maintenance.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.maintenance.entity.MaintenanceSchedule;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MaintenanceScheduleRepository extends BaseMapper<MaintenanceSchedule> {
}