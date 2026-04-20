package com.maintenance.controller;

import com.maintenance.entity.AircraftWorkCardStatus;
import com.maintenance.service.AircraftWorkCardStatusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 飞机工卡状态控制器
 */
@RestController
@RequestMapping("/api/aircraft-work-card")
@CrossOrigin
public class AircraftWorkCardStatusController {
    
    @Autowired
    private AircraftWorkCardStatusService aircraftWorkCardStatusService;
    
    /**
     * 分页查询飞机工卡状态列表
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号
     * @param workCardNumber 工卡编号
     * @return 分页数据
     */
    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String aircraftNumber,
            @RequestParam(required = false) String workCardNumber) {
        return aircraftWorkCardStatusService.list(page, size, aircraftNumber, workCardNumber);
    }
    
    /**
     * 保存飞机工卡状态
     * @param record 工卡状态实体
     * @return 操作结果
     */
    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody AircraftWorkCardStatus record) {
        return aircraftWorkCardStatusService.save(record);
    }
    
    /**
     * 删除飞机工卡状态
     * @param id 记录ID
     * @return 操作结果
     */
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        return aircraftWorkCardStatusService.delete(id);
    }

    @PostMapping("/batch-delete")
    public Map<String, Object> batchDelete(@RequestBody List<Long> ids) {
        return aircraftWorkCardStatusService.batchDelete(ids);
    }
    
    /**
     * 导入Excel文件
     * @param file Excel文件
     * @return 导入结果
     * @throws Exception 导入异常
     */
    @PostMapping("/import")
    public Map<String, Object> importExcel(MultipartFile file) throws Exception {
        return aircraftWorkCardStatusService.importExcel(file);
    }
    
    /**
     * 导出Excel文件
     * @param response HTTP响应对象
     * @throws Exception 导出异常
     */
    @GetMapping("/export")
    public void exportExcel(HttpServletResponse response) throws Exception {
        aircraftWorkCardStatusService.exportExcel(response);
    }
}