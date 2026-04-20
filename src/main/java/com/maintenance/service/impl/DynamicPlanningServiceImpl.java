package com.maintenance.service.impl;

import com.maintenance.entity.DynamicPlanningSettings;
import com.maintenance.entity.DynamicPlanningFlight;
import com.maintenance.entity.FlightSchedule;
import com.maintenance.repository.DynamicPlanningSettingsRepository;
import com.maintenance.repository.DynamicPlanningFlightRepository;
import com.maintenance.service.DynamicPlanningService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.*;

import static com.alibaba.fastjson2.util.DateUtils.parseDate;

/**
 * 动态规划服务实现类
 */
@Service
public class DynamicPlanningServiceImpl implements DynamicPlanningService {
    
    @Autowired
    private DynamicPlanningSettingsRepository settingsRepository;
    @Autowired
    private DynamicPlanningFlightRepository flightRepository;
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> getSettings() {
        DynamicPlanningSettings settings = settingsRepository.selectById(1);
        if (settings == null) {
            settings = new DynamicPlanningSettings();
            settings.setId(1L);
            settings.setArrangeMaintenanceDays(7);
            settings.setMinMaintenanceWindowHours(new BigDecimal("8.0"));
            settings.setTotalTaskHoursPerWindow(new BigDecimal("1.0"));
            settings.setMaxExecutableTasks(10);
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
    public Map<String, Object> saveSettings(DynamicPlanningSettings settings) {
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
    public Map<String, Object> flightList(Integer page, Integer size, String aircraftNumber, String flightDate) {
        QueryWrapper<DynamicPlanningFlight> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null && !aircraftNumber.isEmpty()) {
            wrapper.eq("aircraft_number", aircraftNumber);
        }
        if (flightDate != null && !flightDate.isEmpty()) {
            wrapper.ge("flight_date", flightDate).le("flight_date", flightDate + " 23:59:59");
        }
        wrapper.orderByDesc("flight_date");
        Page<DynamicPlanningFlight> result = flightRepository.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("data", result.getRecords());
        map.put("total", result.getTotal());
        return map;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> saveFlight(DynamicPlanningFlight flight) {
        if (flight.getId() == null) {
            flight.setCreatedAt(new Date());
        }
        flight.setUpdatedAt(new Date());
        if (flight.getId() != null) {
            flightRepository.updateById(flight);
        } else {
            flightRepository.insert(flight);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "保存成功");
        return result;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> deleteFlight(Long id) {
        flightRepository.deleteById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "删除成功");
        return result;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> batchDeleteFlight(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "请选择要删除的记录");
            return result;
        }
        flightRepository.deleteBatchIds(ids);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "成功删除" + ids.size() + "条记录");
        return result;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> importFlight(MultipartFile file) throws Exception {
        InputStream is = file.getInputStream();
        Workbook workbook = new XSSFWorkbook(is);
        Sheet sheet = workbook.getSheetAt(0);
        List<DynamicPlanningFlight> list = new ArrayList<>();
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            DynamicPlanningFlight fs = new DynamicPlanningFlight();
            fs.setCarrier(getCellValue(row.getCell(0)));
            fs.setFlightNumber(getCellValue(row.getCell(1)));
            fs.setFlightDate(parseDate(getCellValue(row.getCell(2))));
            fs.setDepartureAirport(getCellValue(row.getCell(3)));
            fs.setArrivalAirport(getCellValue(row.getCell(4)));
            fs.setBaseStation(getCellValue(row.getCell(5)));
            fs.setAircraftModel(getCellValue(row.getCell(6)));
            fs.setPlannedDepartureTime(parseDate(getCellValue(row.getCell(7))));
            fs.setPlannedArrivalTime(parseDate(getCellValue(row.getCell(8))));
            fs.setFlightType(getCellValue(row.getCell(9)));
            fs.setFlightStatus(getCellValue(row.getCell(10)));
            fs.setAircraftNumber(getCellValue(row.getCell(11)));
            fs.setAuthorizedAircraftModel(getCellValue(row.getCell(12)));
            fs.setEstimatedDepartureTime(parseDate(getCellValue(row.getCell(13))));
            fs.setEstimatedArrivalTime(parseDate(getCellValue(row.getCell(14))));
            fs.setActualDepartureTime(parseDate(getCellValue(row.getCell(15))));
            fs.setActualArrivalTime(parseDate(getCellValue(row.getCell(16))));
            fs.setCreatedAt(new Date());
            fs.setUpdatedAt(new Date());
            list.add(fs);
        }
        // 批量插入数据
        batchInsert(list);
        workbook.close();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "导入成功");
        return result;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void exportFlight(String aircraftNumber, String flightDate, HttpServletResponse response) throws Exception {
        QueryWrapper<DynamicPlanningFlight> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null && !aircraftNumber.isEmpty()) {
            wrapper.eq("aircraft_number", aircraftNumber);
        }
        if (flightDate != null && !flightDate.isEmpty()) {
            wrapper.ge("flight_date", flightDate).le("flight_date", flightDate + " 23:59:59");
        }
        List<DynamicPlanningFlight> list = flightRepository.selectList(wrapper);

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("航班信息");
        String[] headers = {"航班号", "航班日期", "起飞机场", "到达机场", "运营基地", "飞机号", "计划起飞时间", "计划到达时间"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }

        for (int i = 0; i < list.size(); i++) {
            DynamicPlanningFlight flight = list.get(i);
            Row row = sheet.createRow(i + 1);
            row.createCell(0).setCellValue(flight.getFlightNumber());
            if (flight.getFlightDate() != null) {
                row.createCell(1).setCellValue(flight.getFlightDate());
            }
            row.createCell(2).setCellValue(flight.getDepartureAirport());
            row.createCell(3).setCellValue(flight.getArrivalAirport());
            row.createCell(4).setCellValue(flight.getBaseStation());
            row.createCell(5).setCellValue(flight.getAircraftNumber());
            if (flight.getPlannedDepartureTime() != null) {
                row.createCell(6).setCellValue(flight.getPlannedDepartureTime());
            }
            if (flight.getPlannedArrivalTime() != null) {
                row.createCell(7).setCellValue(flight.getPlannedArrivalTime());
            }
        }

        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment;filename=dynamic_planning_flight.xlsx");
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    // ==================== 工具方法 ====================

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

    private Date getCellDateValue(Cell cell) {
        if (cell == null) return null;
        // 处理数值类型的日期单元格
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getDateCellValue();
        }
        // 处理字符串类型的日期
        if (cell.getCellType() == CellType.STRING) {
            String dateStr = cell.getStringCellValue().trim();
            return parseDateString(dateStr);
        }
        return null;
    }

    /**
     * 解析日期字符串
     * 支持多种格式：yyyy-MM-dd HH:mm:ss, yyyy/MM/dd HH:mm:ss, yyyy-MM-dd, yyyy/MM/dd
     * @param dateStr 日期字符串
     * @return Date对象
     */
    private Date parseDateString(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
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
                return sdf.parse(dateStr);
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    /**
     * 批量插入数据
     * @param recordList 数据列表
     */
    private void batchInsert(List<DynamicPlanningFlight> recordList) {
        if (recordList == null || recordList.isEmpty()) return;
        flightRepository.insertList(recordList);
    }
}
