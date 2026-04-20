package com.maintenance.service;

import com.maintenance.entity.FleetInitialization;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

public interface FleetInitializationService {
    
    Map<String, Object> list(Integer page, Integer size, String aircraftNumber);
    
    Map<String, Object> save(FleetInitialization fleet);
    
    Map<String, Object> delete(Long id);

    Map<String, Object> batchDelete(List<Long> ids);
    
    Map<String, Object> importExcel(MultipartFile file) throws Exception;
    
    void exportExcel(String aircraftNumber, HttpServletResponse response) throws Exception;
    
    List<FleetInitialization> getAll(String aircraftNumber);
}
