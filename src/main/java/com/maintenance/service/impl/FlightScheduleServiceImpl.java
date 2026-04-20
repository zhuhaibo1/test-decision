package com.maintenance.service.impl;

import com.maintenance.entity.FlightSchedule;
import com.maintenance.repository.FlightScheduleRepository;
import com.maintenance.service.FlightScheduleService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.util.*;

/**
 * 航班计划服务实现类
 */
@Service
public class FlightScheduleServiceImpl implements FlightScheduleService {
    
    @Autowired
    private FlightScheduleRepository flightScheduleRepository;
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> list(Integer page, Integer size, String aircraftNumber, String flightNumber, String flightDate) {
        QueryWrapper<FlightSchedule> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null && !aircraftNumber.isEmpty()) {
            wrapper.like("aircraft_number", aircraftNumber);
        }
        if (flightNumber != null && !flightNumber.isEmpty()) {
            wrapper.eq("flight_number", flightNumber);
        }
        if (flightDate != null && !flightDate.isEmpty()) {
            wrapper.ge("flight_date", flightDate).le("flight_date", flightDate + " 23:59:59");
        }
        wrapper.orderByDesc("id");
        Page<FlightSchedule> pagination = new Page<>(page, size);
        Page<FlightSchedule> result = flightScheduleRepository.selectPage(pagination, wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("data", result.getRecords());
        map.put("total", result.getTotal());
        return map;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> save(FlightSchedule flightSchedule) {
        if (flightSchedule.getId() == null) {
            flightSchedule.setCreatedAt(new Date());
        }
        flightSchedule.setUpdatedAt(new Date());
        flightScheduleRepository.insert(flightSchedule);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "保存成功");
        return result;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> delete(Long id) {
        flightScheduleRepository.deleteById(id);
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
        flightScheduleRepository.deleteBatchIds(ids);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "成功删除" + ids.size() + "条记录");
        return result;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> importExcel(MultipartFile file) throws Exception {
        InputStream inputStream = file.getInputStream();
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0);
        int count = 0;
        List<FlightSchedule> list = new ArrayList<>();
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            FlightSchedule fs = new FlightSchedule();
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
            count++;
        }
        batchInsert(list);
        workbook.close();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "导入成功 " + count + " 条记录");
        return result;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public void exportExcel(String aircraftNumber, String flightNumber, String flightDate, HttpServletResponse response) throws Exception {
        List<FlightSchedule> list = getAll(aircraftNumber, flightNumber);
        
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("航班计划");
        String[] headers = {"营运人", "航班号", "航班日期", "起飞机场", "到达机场", "运营基地", "排版机型", "计划起飞时间", "计划到达时间", 
            "航班类型", "航班状态", "飞机号", "能力授权机型", "预计起飞时间", "预计到达时间", "实际起飞时间", "实际到达时间"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }
        for (int i = 0; i < list.size(); i++) {
            FlightSchedule fs = list.get(i);
            Row row = sheet.createRow(i + 1);
            row.createCell(0).setCellValue(fs.getCarrier());
            row.createCell(1).setCellValue(fs.getFlightNumber());
            row.createCell(2).setCellValue(fs.getFlightDate() != null ? fs.getFlightDate().toString() : "");
            row.createCell(3).setCellValue(fs.getDepartureAirport());
            row.createCell(4).setCellValue(fs.getArrivalAirport());
            row.createCell(5).setCellValue(fs.getBaseStation());
            row.createCell(6).setCellValue(fs.getAircraftModel());
            row.createCell(7).setCellValue(fs.getPlannedDepartureTime() != null ? fs.getPlannedDepartureTime().toString() : "");
            row.createCell(8).setCellValue(fs.getPlannedArrivalTime() != null ? fs.getPlannedArrivalTime().toString() : "");
            row.createCell(9).setCellValue(fs.getFlightType());
            row.createCell(10).setCellValue(fs.getFlightStatus());
            row.createCell(11).setCellValue(fs.getAircraftNumber());
            row.createCell(12).setCellValue(fs.getAuthorizedAircraftModel());
            row.createCell(13).setCellValue(fs.getEstimatedDepartureTime() != null ? fs.getEstimatedDepartureTime().toString() : "");
            row.createCell(14).setCellValue(fs.getEstimatedArrivalTime() != null ? fs.getEstimatedArrivalTime().toString() : "");
            row.createCell(15).setCellValue(fs.getActualDepartureTime() != null ? fs.getActualDepartureTime().toString() : "");
            row.createCell(16).setCellValue(fs.getActualArrivalTime() != null ? fs.getActualArrivalTime().toString() : "");
        }
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment;filename=flight_schedule.xlsx");
        workbook.write(response.getOutputStream());
        workbook.close();
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<FlightSchedule> getAll(String aircraftNumber, String flightNumber) {
        QueryWrapper<FlightSchedule> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null && !aircraftNumber.isEmpty()) {
            wrapper.like("aircraft_number", aircraftNumber);
        }
        if (flightNumber != null && !flightNumber.isEmpty()) {
            wrapper.eq("flight_number", flightNumber);
        }
        return flightScheduleRepository.selectList(wrapper);
    }
    
    /**
     * 获取单元格值
     * @param cell 单元格
     * @return 单元格字符串值
     */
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
    private void batchInsert(List<FlightSchedule> recordList) {
        if (recordList == null || recordList.isEmpty()) return;
        flightScheduleRepository.insertList(recordList);
    }
}
