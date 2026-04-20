package com.maintenance.service.impl;

import com.maintenance.entity.ACheckPlanGenerated;
import com.maintenance.entity.AircraftWorkCardStatus;
import com.maintenance.repository.AircraftWorkCardStatusRepository;
import com.maintenance.service.AircraftWorkCardStatusService;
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

/**
 * 飞机工卡状态服务实现类
 */
@Service
public class AircraftWorkCardStatusServiceImpl implements AircraftWorkCardStatusService {
    
    @Autowired
    private AircraftWorkCardStatusRepository repository;
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> list(Integer page, Integer size, String aircraftNumber, String workCardNumber) {
        QueryWrapper<AircraftWorkCardStatus> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null && !aircraftNumber.isEmpty()) {
            wrapper.eq("aircraft_number", aircraftNumber);
        }
        if (workCardNumber != null && !workCardNumber.isEmpty()) {
            wrapper.like("work_card_number", workCardNumber);
        }
        wrapper.orderByDesc("id");
        Page<AircraftWorkCardStatus> pagination = new Page<>(page, size);
        Page<AircraftWorkCardStatus> result = repository.selectPage(pagination, wrapper);
        Map<String, Object> response = new HashMap<>();
        response.put("data", result.getRecords());
        response.put("total", result.getTotal());
        return response;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> save(AircraftWorkCardStatus record) {
        if (record.getId() == null) {
            record.setCreatedAt(new Date());
        }
        record.setUpdatedAt(new Date());
        if (record.getId() != null) {
            repository.updateById(record);
        } else {
            repository.insert(record);
        }
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "保存成功");
        return response;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> delete(Long id) {
        repository.deleteById(id);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "删除成功");
        return response;
    }

    @Override
    public Map<String, Object> batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "请选择要删除的记录");
            return response;
        }
        repository.deleteBatchIds(ids);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "成功删除" + ids.size() + "条记录");
        return response;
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
        List<AircraftWorkCardStatus> records = new ArrayList<>();
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            AircraftWorkCardStatus card = new AircraftWorkCardStatus();
            card.setAircraftNumber(getCellValue(row.getCell(0)));
            card.setTaskType(getCellValue(row.getCell(1)));
            card.setWorkCardNumber(getCellValue(row.getCell(2)));
            card.setWorkCardTitle(getCellValue(row.getCell(3)));
            card.setOriginalFhInterval(parseBigDecimal(getCellValue(row.getCell(4))));
            card.setOriginalFcInterval(getCellValue(row.getCell(5)));
            card.setOriginalDyInterval(getCellValue(row.getCell(6)));
            card.setLastCompletionTimeFh(getCellValue(row.getCell(7)));
            card.setLastCompletionTimeFc(getCellValue(row.getCell(8)));
            card.setLastCompletionTimeDy(getCellValue(row.getCell(9)));
            card.setManHours(parseBigDecimal(getCellValue(row.getCell(10))));
            card.setIsCompleted(parseInt(getCellValue(row.getCell(11))));
            card.setCompletionTime(parseDate(getCellValue(row.getCell(12))));
            card.setCreatedAt(new Date());
            card.setUpdatedAt(new Date());
            records.add(card);
            count++;
        }
        // 插入数据
        batchInsert(records);

        workbook.close();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "导入成功 " + count + " 条记录");
        return response;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public void exportExcel(HttpServletResponse response) throws Exception {
        List<AircraftWorkCardStatus> list = getAll();
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("飞机工卡状态");
        String[] headers = {"飞机号", "任务类型", "工卡编号", "工卡标题", "原始FH间隙", "原始FC间隙", "原始DY间隙", 
            "上次完成时间FH", "上次完成时间FC", "上次完成时间DY", "工时", "是否完成", "完成时间"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }
        for (int i = 0; i < list.size(); i++) {
            AircraftWorkCardStatus card = list.get(i);
            Row row = sheet.createRow(i + 1);
            row.createCell(0).setCellValue(card.getAircraftNumber());
            row.createCell(1).setCellValue(card.getTaskType());
            row.createCell(2).setCellValue(card.getWorkCardNumber());
            row.createCell(3).setCellValue(card.getWorkCardTitle());
            row.createCell(4).setCellValue(card.getOriginalFhInterval() != null ? card.getOriginalFhInterval().doubleValue() : 0);
            row.createCell(5).setCellValue(card.getOriginalFcInterval() != null ? card.getOriginalFcInterval() : "");
            row.createCell(6).setCellValue(card.getOriginalDyInterval() != null ? card.getOriginalDyInterval() : "");
            row.createCell(7).setCellValue(card.getLastCompletionTimeFh() != null ? card.getLastCompletionTimeFh() : "");
            row.createCell(8).setCellValue(card.getLastCompletionTimeFc() != null ? card.getLastCompletionTimeFc() : "");
            row.createCell(9).setCellValue(card.getLastCompletionTimeDy() != null ? card.getLastCompletionTimeDy() : "");
            row.createCell(10).setCellValue(card.getManHours() != null ? card.getManHours().doubleValue() : 0);
            row.createCell(11).setCellValue(card.getIsCompleted() != null ? card.getIsCompleted() : 0);
            row.createCell(12).setCellValue(card.getCompletionTime() != null ? card.getCompletionTime().toString() : "");
        }
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment;filename=aircraft_work_card.xlsx");
        workbook.write(response.getOutputStream());
        workbook.close();
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public List<AircraftWorkCardStatus> getAll() {
        return repository.selectList(null);
    }

    /**
     * 批量插入数据
     * @param recordList 数据列表
     */
    private void batchInsert(List<AircraftWorkCardStatus> recordList) {
        if (recordList == null || recordList.isEmpty()) return;
        repository.insertList(recordList);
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
            default: return "";
        }
    }
    
    /**
     * 解析BigDecimal
     * @param value 字符串值
     * @return BigDecimal对象
     */
    private BigDecimal parseBigDecimal(String value) {
        if (value == null || value.isEmpty()) return null;
        try { return new BigDecimal(value); } catch (Exception e) { return null; }
    }
    
    /**
     * 解析Integer
     * @param value 字符串值
     * @return Integer对象
     */
    private Integer parseInt(String value) {
        if (value == null || value.isEmpty()) return null;
        try { return Integer.parseInt(value); } catch (Exception e) { return null; }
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
}
