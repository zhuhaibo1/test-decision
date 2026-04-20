package com.maintenance.service;

import com.maintenance.entity.FlightSchedule;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 航班计划服务接口
 */
public interface FlightScheduleService {
    
    /**
     * 分页查询航班计划列表
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号（可选）
     * @param flightNumber 航班号（可选）
     * @param flightDate 航班日期（可选）
     * @return 包含数据和总数的Map
     */
    Map<String, Object> list(Integer page, Integer size, String aircraftNumber, String flightNumber, String flightDate);
    
    /**
     * 保存航班计划
     * @param flightSchedule 航班计划实体
     * @return 操作结果
     */
    Map<String, Object> save(FlightSchedule flightSchedule);
    
    /**
     * 删除航班计划
     * @param id 记录ID
     * @return 操作结果
     */
    Map<String, Object> delete(Long id);

    Map<String, Object> batchDelete(List<Long> ids);
    
    /**
     * 导入Excel文件
     * @param file Excel文件
     * @return 导入结果
     * @throws Exception 导入异常
     */
    Map<String, Object> importExcel(MultipartFile file) throws Exception;
    
    /**
     * 导出Excel文件
     * @param aircraftNumber 飞机号（可选）
     * @param flightNumber 航班号（可选）
     * @param flightDate 航班日期（可选）
     * @param response HTTP响应对象
     * @throws Exception 导出异常
     */
    void exportExcel(String aircraftNumber, String flightNumber, String flightDate, HttpServletResponse response) throws Exception;
    
    /**
     * 获取所有航班计划
     * @param aircraftNumber 飞机号（可选）
     * @param flightNumber 航班号（可选）
     * @return 航班计划列表
     */
    List<FlightSchedule> getAll(String aircraftNumber, String flightNumber);
}
