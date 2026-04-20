package com.maintenance.controller;

import com.maintenance.entity.FlightSchedule;
import com.maintenance.service.FlightScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 航班计划控制器
 */
@RestController
@RequestMapping("/api/flight-schedule")
@CrossOrigin
public class FlightScheduleController {
    
    @Autowired
    private FlightScheduleService flightScheduleService;
    
    /**
     * 分页查询航班计划列表
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号
     * @param flightNumber 航班号
     * @param flightDate 航班日期
     * @return 分页数据
     */
    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String aircraftNumber,
            @RequestParam(required = false) String flightNumber,
            @RequestParam(required = false) String flightDate) {
        return flightScheduleService.list(page, size, aircraftNumber, flightNumber, flightDate);
    }
    
    /**
     * 保存航班计划
     * @param flightSchedule 航班计划实体
     * @return 操作结果
     */
    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody FlightSchedule flightSchedule) {
        return flightScheduleService.save(flightSchedule);
    }
    
    /**
     * 删除航班计划
     * @param id 记录ID
     * @return 操作结果
     */
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        return flightScheduleService.delete(id);
    }

    @PostMapping("/batch-delete")
    public Map<String, Object> batchDelete(@RequestBody List<Long> ids) {
        return flightScheduleService.batchDelete(ids);
    }
    
    /**
     * 导入Excel文件
     * @param file Excel文件
     * @return 导入结果
     * @throws Exception 导入异常
     */
    @PostMapping("/import")
    public Map<String, Object> importExcel(MultipartFile file) throws Exception {
        return flightScheduleService.importExcel(file);
    }
    
    /**
     * 导出Excel文件
     * @param aircraftNumber 飞机号
     * @param flightNumber 航班号
     * @param flightDate 航班日期
     * @param response HTTP响应对象
     * @throws Exception 导出异常
     */
    @GetMapping("/export")
    public void exportExcel(@RequestParam(required = false) String aircraftNumber, 
            @RequestParam(required = false) String flightNumber, 
            @RequestParam(required = false) String flightDate, 
            HttpServletResponse response) throws Exception {
        flightScheduleService.exportExcel(aircraftNumber, flightNumber, flightDate, response);
    }
}