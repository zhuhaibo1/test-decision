package com.maintenance.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.maintenance.entity.TypeTwoNonRoutineTask;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TypeTwoNonRoutineTaskRepository extends BaseMapper<TypeTwoNonRoutineTask> {
    void insertList(List<TypeTwoNonRoutineTask> recordList);
}