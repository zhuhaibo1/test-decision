package com.maintenance.service.impl;

import com.maintenance.entity.FleetInitialization;
import com.maintenance.repository.FleetInitializationRepository;
import com.maintenance.service.FleetInitializationService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.*;

@Service
public class FleetInitializationServiceImpl implements FleetInitializationService {
    
    @Autowired
    private FleetInitializationRepository fleetInitializationRepository;
    
    @Override
    public Map<String, Object> list(Integer page, Integer size, String aircraftNumber) {
        QueryWrapper<FleetInitialization> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null && !aircraftNumber.isEmpty()) {
            wrapper.eq("aircraft_number", aircraftNumber);
        }
        wrapper.orderByDesc("id");
        Page<FleetInitialization> pagination = new Page<>(page, size);
        Page<FleetInitialization> result = fleetInitializationRepository.selectPage(pagination, wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("data", result.getRecords());
        map.put("total", result.getTotal());
        return map;
    }
    
    @Override
    public Map<String, Object> save(FleetInitialization fleet) {
        if (fleet.getId() == null) {
            fleet.setCreatedAt(new Date());
        }
        fleet.setUpdatedAt(new Date());
        if (fleet.getId() != null) {
            fleetInitializationRepository.updateById(fleet);
        } else {
            fleetInitializationRepository.insert(fleet);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "保存成功");
        return result;
    }
    
    @Override
    public Map<String, Object> delete(Long id) {
        fleetInitializationRepository.deleteById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "删除成功");
        return result;
    }

    @Override
    public Map<String, Object> batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "请选择要删除的记录");
            return result;
        }
        fleetInitializationRepository.deleteBatchIds(ids);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "成功删除" + ids.size() + "条记录");
        return result;
    }
    
    @Override
    public Map<String, Object> importExcel(MultipartFile file) throws Exception {
        InputStream inputStream = file.getInputStream();
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0);
        int count = 0;
        List<FleetInitialization> fleetList = new ArrayList<>();
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            FleetInitialization fleet = new FleetInitialization();
            fleet.setAircraftNumber(getCellValue(row.getCell(0)));
            fleet.setLastACheckFlightHours(parseBigDecimal(getCellValue(row.getCell(1))));
            // 处理日期类型 - 直接获取日期值
            fleet.setLastFlightHours(getCellDateValue(row.getCell(2)));
            fleet.setCreatedAt(new Date());
            fleet.setUpdatedAt(new Date());
            fleetList.add(fleet);
            count++;
        }
        batchInsert(fleetList);
        workbook.close();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "导入成功 " + count + " 条记录");
        return result;
    }
    
    @Override
    public void exportExcel(String aircraftNumber, HttpServletResponse response) throws Exception {
        List<FleetInitialization> list = getAll(aircraftNumber);
        
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("机队初始化");
        String[] headers = {"飞机号", "上次A检经过时间", "上次飞行时间"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }
        for (int i = 0; i < list.size(); i++) {
            FleetInitialization fleet = list.get(i);
            Row row = sheet.createRow(i + 1);
            row.createCell(0).setCellValue(fleet.getAircraftNumber());
            row.createCell(1).setCellValue(fleet.getLastACheckFlightHours() != null ? fleet.getLastACheckFlightHours().doubleValue() : 0);
            // 日期类型直接设置，POI会自动处理为Excel日期格式
            if (fleet.getLastFlightHours() != null) {
                row.createCell(2).setCellValue(fleet.getLastFlightHours());
            } else {
                row.createCell(2).setCellValue("");
            }
        }
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment;filename=fleet_initialization.xlsx");
        workbook.write(response.getOutputStream());
        workbook.close();
    }
    
    @Override
    public List<FleetInitialization> getAll(String aircraftNumber) {
        QueryWrapper<FleetInitialization> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null && !aircraftNumber.isEmpty()) {
            wrapper.eq("aircraft_number", aircraftNumber);
        }
        return fleetInitializationRepository.selectList(wrapper);
    }
    
    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue().trim();
            case NUMERIC: 
                // 处理Excel日期类型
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
    
    /**
     * 获取单元格的日期值
     * 专门处理Excel日期类型单元格
     * @param cell Excel单元格
     * @return Date对象
     */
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
    
    /**
     * 解析日期时间字符串
     * 支持多种格式：yyyy-MM-dd HH:mm:ss, yyyy/MM/dd HH:mm:ss, yyyy-MM-dd, yyyy/MM/dd
     * @param value 日期字符串
     * @return Date对象
     */
    private Date parseDate(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            // 尝试解析带时间的格式
            String[] dateTimePatterns = {
                "yyyy-MM-dd HH:mm:ss",
                "yyyy/MM/dd HH:mm:ss",
                "yyyy-MM-dd HH:mm",
                "yyyy/MM/dd HH:mm"
            };
            for (String pattern : dateTimePatterns) {
                try {
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(pattern);
                    sdf.setLenient(false);
                    return sdf.parse(value);
                } catch (Exception ignored) {
                }
            }
            // 尝试解析日期格式
            String[] datePatterns = {
                "yyyy-MM-dd",
                "yyyy/MM/dd"
            };
            for (String pattern : datePatterns) {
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
    /**
     * 批量插入数据
     * @param recordList 数据列表
     */
    private void batchInsert(List<FleetInitialization> recordList) {
        if (recordList == null || recordList.isEmpty()) return;
        fleetInitializationRepository.insertList(recordList);
    }


}
