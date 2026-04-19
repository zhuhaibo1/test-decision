package com.maintenance.controller;

import com.maintenance.entity.TaskCompletionRecord;
import com.maintenance.service.TaskCompletionRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 任务完成记录控制器
 */
@RestController
@RequestMapping("/api/task-completion")
@CrossOrigin
public class TaskCompletionRecordController {
    
    @Autowired
    private TaskCompletionRecordService taskCompletionRecordService;
    
    /**
     * 分页查询任务完成记录列表
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号
     * @return 分页数据
     */
    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String aircraftNumber) {
        return taskCompletionRecordService.list(page, size, aircraftNumber);
    }
    
    /**
     * 更新任务完成记录
     * @param id 记录ID
     * @param record 记录实体
     * @return 操作结果
     */
    @PostMapping("/update/{id}")
    public Map<String, Object> update(@PathVariable Long id, @RequestBody TaskCompletionRecord record) {
        return taskCompletionRecordService.update(id, record);
    }
}