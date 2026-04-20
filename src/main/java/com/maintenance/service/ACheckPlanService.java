package com.maintenance.service;

import com.maintenance.entity.ACheckPlanSettings;
import com.maintenance.entity.ACheckPlanGenerated;

import java.util.Map;

/**
 * A检计划服务接口
 */
public interface ACheckPlanService {
    
    /**
     * 获取A检计划设置
     * @return 设置信息
     */
    Map<String, Object> getSettings();
    
    /**
     * 保存A检计划设置
     * @param settings 设置实体
     * @return 操作结果
     */
    Map<String, Object> saveSettings(ACheckPlanSettings settings);
    
    /**
     * 分页查询A检计划生成记录
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号（可选）
     * @return 分页数据
     */
    Map<String, Object> generatedList(Integer page, Integer size, String aircraftNumber);
    
    /**
     * 从Excel文件导入A检计划并查询
     * 先清空数据库，然后从Excel导入数据，最后返回查询结果
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号（可选）
     * @return 分页数据
     */
    Map<String, Object> importFromExcelAndQuery(Integer page, Integer size, String aircraftNumber);
}
