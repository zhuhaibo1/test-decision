package com.maintenance.service.impl;

import com.maintenance.entity.ACheckPlanSettings;
import com.maintenance.entity.ACheckPlanGenerated;
import com.maintenance.repository.ACheckPlanSettingsRepository;
import com.maintenance.repository.ACheckPlanGeneratedRepository;
import com.maintenance.service.ACheckPlanService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileInputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A检计划服务实现类
 */
@Service
public class ACheckPlanServiceImpl implements ACheckPlanService {
    
    @Autowired
    private ACheckPlanSettingsRepository settingsRepository;
    @Autowired
    private ACheckPlanGeneratedRepository generatedRepository;
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> getSettings() {
        ACheckPlanSettings settings = settingsRepository.selectById(1);
        if (settings == null) {
            settings = new ACheckPlanSettings();
            settings.setId(1L);
            settings.setTaskReleaseAdvanceDays(30);
            settings.setAvgDailyFlightHours(new BigDecimal("8.0"));
            settings.setAvgDailyFlightCycles(new BigDecimal("1.0"));
            settings.setACheckInterval(500);
            settings.setSimulationPeriod(365);
            settings.setSimulationYears(1);
            settingsRepository.insert(settings);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("data", settings);
        return result;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> saveSettings(ACheckPlanSettings settings) {
        settings.setId(1L);
        settings.setUpdatedAt(new Date());
        settingsRepository.updateById(settings);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "保存成功");
        return result;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> generatedList(Integer page, Integer size, String aircraftNumber) {
        QueryWrapper<ACheckPlanGenerated> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null && !aircraftNumber.isEmpty()) {
            wrapper.eq("aircraft_number", aircraftNumber);
        }
        wrapper.orderByDesc("planned_execution_date");
        Page<ACheckPlanGenerated> pagination = new Page<>(page, size);
        Page<ACheckPlanGenerated> result = generatedRepository.selectPage(pagination, wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("data", result.getRecords());
        map.put("total", result.getTotal());
        return map;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Map<String, Object> importFromExcelAndQuery(Integer page, Integer size, String aircraftNumber) {
        // 1. 清空原有数据
        generatedRepository.delete(new QueryWrapper<>());
        
        // 2. 从Excel文件读取数据
        String excelPath = "data" + File.separator + "Output" + File.separator + "A检计划.xlsx";
        File excelFile = new File(excelPath);
        
        if (excelFile.exists()) {
            try (FileInputStream fis = new FileInputStream(excelFile);
                 Workbook workbook = new XSSFWorkbook(fis)) {
                
                Sheet sheet = workbook.getSheetAt(0);
                List<ACheckPlanGenerated> recordList = new ArrayList<>();
                Date now = new Date();
                
                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);
                    if (row == null) continue;
                    
                    ACheckPlanGenerated record = new ACheckPlanGenerated();
                    record.setAircraftNumber(getCellValue(row.getCell(0)));
                    record.setAdvanceReleaseDate(getCellDateValue(row.getCell(1)));
                    record.setPlannedExecutionDate(getCellDateValue(row.getCell(2)));
                    record.setWorkCardNumber(getCellValue(row.getCell(3)));
                    record.setTotalManHours(parseBigDecimal(getCellValue(row.getCell(4))));
                    record.setCreatedAt(now);
                    record.setUpdatedAt(now);
                    
                    recordList.add(record);
                }
                
                // 插入数据
                if (!recordList.isEmpty()) {
                    batchInsert(recordList);
                }
            } catch (Exception e) {
                throw new RuntimeException("读取Excel文件失败: " + e.getMessage(), e);
            }
        }
        
        // 3. 返回查询结果
        return generatedList(page, size, aircraftNumber);
    }
    
    /**
     * 批量插入数据
     * @param recordList 数据列表
     */
    private void batchInsert(List<ACheckPlanGenerated> recordList) {
        if (recordList == null || recordList.isEmpty()) return;
        generatedRepository.insertList(recordList);
    }
    
    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue().trim();
            case NUMERIC: 
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                }
                // 处理数值类型：如果是整数则去掉小数点
                double numericValue = cell.getNumericCellValue();
                if (numericValue == (long) numericValue) {
                    return String.valueOf((long) numericValue);
                } else {
                    return String.valueOf(numericValue);
                }
            case BOOLEAN: return cell.getBooleanCellValue() + "";
            default: return "";
        }
    }
    
    private BigDecimal parseBigDecimal(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            return new BigDecimal(value);
        } catch (Exception e) {
            return null;
        }
    }
    
    private Date getCellDateValue(Cell cell) {
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getDateCellValue();
        }
        if (cell.getCellType() == CellType.STRING) {
            return parseDate(cell.getStringCellValue().trim());
        }
        return null;
    }
    
    private Date parseDate(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            String[] patterns = {
                "yyyy-MM-dd HH:mm:ss",
                "yyyy/MM/dd HH:mm:ss",
                "yyyy-MM-dd HH:mm",
                "yyyy/MM/dd HH:mm",
                "yyyy-MM-dd",
                "yyyy/MM/dd"
            };
            for (String pattern : patterns) {
                try {
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(pattern);
                    sdf.setLenient(false);
                    return sdf.parse(value);
                } catch (Exception ignored) {
                }
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
