package com.maintenance.service;

import com.maintenance.entity.TaskCompletionRecord;

import java.util.Map;

/**
 * 任务完成记录服务接口
 */
public interface TaskCompletionRecordService {
    
    /**
     * 分页查询任务完成记录列表
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号（可选）
     * @return 分页数据
     */
    Map<String, Object> list(Integer page, Integer size, String aircraftNumber);
    
    /**
     * 更新任务完成记录
     * @param id 记录ID
     * @param record 记录实体
     * @return 操作结果
     */
    Map<String, Object> update(Long id, TaskCompletionRecord record);
}
