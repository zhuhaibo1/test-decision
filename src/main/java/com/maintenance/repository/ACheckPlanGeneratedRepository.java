package com.maintenance.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.maintenance.entity.ACheckPlanGenerated;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ACheckPlanGeneratedRepository extends BaseMapper<ACheckPlanGenerated> {
    void insertList(List<ACheckPlanGenerated> recordList);
}