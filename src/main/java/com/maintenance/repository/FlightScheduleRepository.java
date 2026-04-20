package com.maintenance.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.maintenance.entity.FlightSchedule;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface FlightScheduleRepository extends BaseMapper<FlightSchedule> {
    void insertList(List<FlightSchedule> recordList);
}