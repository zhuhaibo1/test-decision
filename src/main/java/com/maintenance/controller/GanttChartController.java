package com.maintenance.controller;

import com.maintenance.service.GanttChartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 甘特图控制器
 */
@RestController
@RequestMapping("/api/gantt")
@CrossOrigin
public class GanttChartController {
    
    @Autowired
    private GanttChartService ganttChartService;
    
    /**
     * 获取甘特图数据
     * @param aircraftNumber 飞机号
     * @return 甘特图数据
     */
    @GetMapping("/data")
    public Map<String, Object> ganttData(@RequestParam(required = false) String aircraftNumber) {
        return ganttChartService.ganttData(aircraftNumber);
    }
    
    /**
     * 分页查询维修计划调度列表
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号
     * @return 分页数据
     */
    @GetMapping("/schedule/list")
    public Map<String, Object> scheduleList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String aircraftNumber) {
        return ganttChartService.scheduleList(page, size, aircraftNumber);
    }
}