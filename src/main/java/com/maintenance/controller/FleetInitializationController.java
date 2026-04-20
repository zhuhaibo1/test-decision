package com.maintenance.controller;

import com.maintenance.entity.FleetInitialization;
import com.maintenance.service.FleetInitializationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/fleet-initialization")
@CrossOrigin
public class FleetInitializationController {
    
    @Autowired
    private FleetInitializationService fleetInitializationService;
    
    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String aircraftNumber) {
        return fleetInitializationService.list(page, size, aircraftNumber);
    }
    
    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody FleetInitialization fleet) {
        return fleetInitializationService.save(fleet);
    }
    
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        return fleetInitializationService.delete(id);
    }

    @PostMapping("/batch-delete")
    public Map<String, Object> batchDelete(@RequestBody List<Long> ids) {
        return fleetInitializationService.batchDelete(ids);
    }
    
    @PostMapping("/import")
    public Map<String, Object> importExcel(MultipartFile file) throws Exception {
        return fleetInitializationService.importExcel(file);
    }
    
    @GetMapping("/export")
    public void exportExcel(@RequestParam(required = false) String aircraftNumber, HttpServletResponse response) throws Exception {
        fleetInitializationService.exportExcel(aircraftNumber, response);
    }
}