package com.maintenance.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.maintenance.entity.TaskCompletionRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TaskCompletionRecordRepository extends BaseMapper<TaskCompletionRecord> {
}