package com.maintenance.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.maintenance.entity.AircraftWorkCardStatus;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AircraftWorkCardStatusRepository extends BaseMapper<AircraftWorkCardStatus> {
    void insertList(List<AircraftWorkCardStatus> recordList);
}