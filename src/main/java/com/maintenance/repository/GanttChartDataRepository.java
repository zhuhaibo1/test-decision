package com.maintenance.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.maintenance.entity.GanttChartData;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GanttChartDataRepository extends BaseMapper<GanttChartData> {
}