package com.maintenance.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.maintenance.entity.TypeOneNonRoutineTask;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TypeOneNonRoutineTaskRepository extends BaseMapper<TypeOneNonRoutineTask> {
    void insertList(List<TypeOneNonRoutineTask> recordList);
}