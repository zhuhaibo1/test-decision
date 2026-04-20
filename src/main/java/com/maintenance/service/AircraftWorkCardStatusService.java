package com.maintenance.service;

import com.maintenance.entity.AircraftWorkCardStatus;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 飞机工卡状态服务接口
 */
public interface AircraftWorkCardStatusService {
    
    /**
     * 分页查询飞机工卡状态列表
     * @param page 页码
     * @param size 每页大小
     * @param aircraftNumber 飞机号（可选）
     * @param workCardNumber 工卡编号（可选）
     * @return 包含数据和总数的Map
     */
    Map<String, Object> list(Integer page, Integer size, String aircraftNumber, String workCardNumber);
    
    /**
     * 保存飞机工卡状态
     * @param record 工卡状态实体
     * @return 操作结果
     */
    Map<String, Object> save(AircraftWorkCardStatus record);
    
    /**
     * 删除飞机工卡状态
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
     * @param response HTTP响应对象
     * @throws Exception 导出异常
     */
    void exportExcel(HttpServletResponse response) throws Exception;
    
    /**
     * 获取所有飞机工卡状态
     * @return 工卡状态列表
     */
    List<AircraftWorkCardStatus> getAll();
}
