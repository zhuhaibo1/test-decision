package com.maintenance.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.maintenance.entity.PredictedMaintenanceTask;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PredictedMaintenanceTaskRepository extends BaseMapper<PredictedMaintenanceTask> {
    void insertList(List<PredictedMaintenanceTask> recordList);
}