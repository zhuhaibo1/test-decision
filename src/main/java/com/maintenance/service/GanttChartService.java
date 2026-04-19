package com.maintenance.service;

import java.util.Map;

/**
 * 甘特图服务接口
 */
public interface GanttChartService {
    
    /**
     * 获取甘特图数据
     * @param aircraftNumber 飞机号（可选）
     * @return 甘特图数据
     */
    Map<String, Object> ganttData(String aircraftNumber);
    
    /**
     * 分页查询维修计划调度列表
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号（可选）
     * @return 分页数据
     */
    Map<String, Object> scheduleList(Integer page, Integer size, String aircraftNumber);
}
