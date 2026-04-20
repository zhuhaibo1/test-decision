package com.maintenance.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.maintenance.entity.FleetInitialization;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface FleetInitializationRepository extends BaseMapper<FleetInitialization> {
    void insertList(List<FleetInitialization> recordList);
}