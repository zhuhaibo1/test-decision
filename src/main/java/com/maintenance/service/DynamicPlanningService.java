package com.maintenance.service;

import com.maintenance.entity.DynamicPlanningSettings;
import com.maintenance.entity.DynamicPlanningFlight;

import java.util.Map;

/**
 * 动态规划服务接口
 */
public interface DynamicPlanningService {
    
    /**
     * 获取动态规划设置
     * @return 设置信息
     */
    Map<String, Object> getSettings();
    
    /**
     * 保存动态规划设置
     * @param settings 设置实体
     * @return 操作结果
     */
    Map<String, Object> saveSettings(DynamicPlanningSettings settings);
    
    /**
     * 分页查询动态规划航班列表
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号（可选）
     * @param flightDate 航班日期（可选）
     * @return 分页数据
     */
    Map<String, Object> flightList(Integer page, Integer size, String aircraftNumber, String flightDate);
    
    /**
     * 保存动态规划航班
     * @param flight 航班实体
     * @return 操作结果
     */
    Map<String, Object> saveFlight(DynamicPlanningFlight flight);
    
    /**
     * 删除动态规划航班
     * @param id 记录ID
     * @return 操作结果
     */
    Map<String, Object> deleteFlight(Long id);
}
