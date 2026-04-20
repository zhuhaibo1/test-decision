package com.maintenance.controller;

import com.maintenance.entity.DynamicPlanningSettings;
import com.maintenance.entity.DynamicPlanningFlight;
import com.maintenance.service.DynamicPlanningService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 动态规划控制器
 */
@RestController
@RequestMapping("/api/dynamic-planning")
@CrossOrigin
public class DynamicPlanningController {
    
    @Autowired
    private DynamicPlanningService dynamicPlanningService;
    
    /**
     * 获取动态规划设置
     * @return 设置信息
     */
    @GetMapping("/settings")
    public Map<String, Object> getSettings() {
        return dynamicPlanningService.getSettings();
    }
    
    /**
     * 保存动态规划设置
     * @param settings 设置实体
     * @return 操作结果
     */
    @PostMapping("/settings/save")
    public Map<String, Object> saveSettings(@RequestBody DynamicPlanningSettings settings) {
        return dynamicPlanningService.saveSettings(settings);
    }
    
    /**
     * 分页查询动态规划航班列表
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号
     * @param flightDate 航班日期
     * @return 分页数据
     */
    @GetMapping("/flight/list")
    public Map<String, Object> flightList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String aircraftNumber,
            @RequestParam(required = false) String flightDate) {
        return dynamicPlanningService.flightList(page, size, aircraftNumber, flightDate);
    }
    
    /**
     * 保存动态规划航班
     * @param flight 航班实体
     * @return 操作结果
     */
    @PostMapping("/flight/save")
    public Map<String, Object> saveFlight(@RequestBody DynamicPlanningFlight flight) {
        return dynamicPlanningService.saveFlight(flight);
    }
    
    /**
     * 删除动态规划航班
     * @param id 记录ID
     * @return 操作结果
     */
    @DeleteMapping("/flight/delete/{id}")
    public Map<String, Object> deleteFlight(@PathVariable Long id) {
        return dynamicPlanningService.deleteFlight(id);
    }

    /**
     * 批量删除动态规划航班
     * @param ids 记录ID列表
     * @return 操作结果
     */
    @PostMapping("/flight/batch-delete")
    public Map<String, Object> batchDeleteFlight(@RequestBody List<Long> ids) {
        return dynamicPlanningService.batchDeleteFlight(ids);
    }
    
    /**
     * 导入动态规划航班Excel
     * @param file Excel文件
     * @return 导入结果
     * @throws Exception 导入异常
     */
    @PostMapping("/flight/import")
    public Map<String, Object> importFlight(MultipartFile file) throws Exception {
        return dynamicPlanningService.importFlight(file);
    }
    
    /**
     * 导出动态规划航班Excel
     * @param aircraftNumber 飞机号（可选）
     * @param flightDate 航班日期（可选）
     * @param response HTTP响应对象
     * @throws Exception 导出异常
     */
    @GetMapping("/flight/export")
    public void exportFlight(@RequestParam(required = false) String aircraftNumber,
                             @RequestParam(required = false) String flightDate,
                             HttpServletResponse response) throws Exception {
        dynamicPlanningService.exportFlight(aircraftNumber, flightDate, response);
    }
}