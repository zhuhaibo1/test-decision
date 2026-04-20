package com.maintenance.controller;

import com.maintenance.entity.ACheckPlanSettings;
import com.maintenance.service.ACheckPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * A检计划控制器
 */
@RestController
@RequestMapping("/api/a-check-plan")
@CrossOrigin
public class ACheckPlanController {
    
    @Autowired
    private ACheckPlanService aCheckPlanService;
    
    /**
     * 获取A检计划设置
     * @return 设置信息
     */
    @GetMapping("/settings")
    public Map<String, Object> getSettings() {
        return aCheckPlanService.getSettings();
    }
    
    /**
     * 保存A检计划设置
     * @param settings 设置实体
     * @return 操作结果
     */
    @PostMapping("/settings/save")
    public Map<String, Object> saveSettings(@RequestBody ACheckPlanSettings settings) {
        return aCheckPlanService.saveSettings(settings);
    }
    
    /**
     * 分页查询A检计划生成记录
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号
     * @return 分页数据
     */
    @GetMapping("/generated/list")
    public Map<String, Object> generatedList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String aircraftNumber) {
        return aCheckPlanService.generatedList(page, size, aircraftNumber);
    }
    
    /**
     * 从Excel导入A检计划并查询
     * 先清空数据库，从data/Output/A检计划.xlsx读取数据导入，然后返回查询结果
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号
     * @return 分页数据
     */
    @GetMapping("/generated/import-and-query")
    public Map<String, Object> importFromExcelAndQuery(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String aircraftNumber) {
        return aCheckPlanService.importFromExcelAndQuery(page, size, aircraftNumber);
    }
}