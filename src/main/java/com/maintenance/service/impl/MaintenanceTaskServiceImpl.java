package com.maintenance.service.impl;

import com.maintenance.entity.PlannedMaintenanceTask;
import com.maintenance.entity.PredictedMaintenanceTask;
import com.maintenance.entity.TypeOneNonRoutineTask;
import com.maintenance.entity.TypeTwoNonRoutineTask;
import com.maintenance.repository.PlannedMaintenanceTaskRepository;
import com.maintenance.repository.PredictedMaintenanceTaskRepository;
import com.maintenance.repository.TypeOneNonRoutineTaskRepository;
import com.maintenance.repository.TypeTwoNonRoutineTaskRepository;
import com.maintenance.service.MaintenanceTaskService;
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

/**
 * 维修任务服务实现类
 */
@Service
public class MaintenanceTaskServiceImpl implements MaintenanceTaskService {
    
    @Autowired
    private PlannedMaintenanceTaskRepository plannedRepo;
    @Autowired
    private PredictedMaintenanceTaskRepository predictedRepo;
    @Autowired
    private TypeOneNonRoutineTaskRepository type1Repo;
    @Autowired
    private TypeTwoNonRoutineTaskRepository type2Repo;
    
    // ==================== 计划维修任务 ====================
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> plannedList(Integer page, Integer size, String aircraftNumber) {
        QueryWrapper<PlannedMaintenanceTask> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null) wrapper.eq("aircraft_number", aircraftNumber);
        wrapper.orderByDesc("deadline_date");
        Page<PlannedMaintenanceTask> result = plannedRepo.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("data", result.getRecords());
        map.put("total", result.getTotal());
        return map;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> savePlanned(PlannedMaintenanceTask task) {
        if (task.getId() == null) {
            task.setCreatedAt(new Date());
        }
        task.setUpdatedAt(new Date());
        if (task.getId() != null) {
            plannedRepo.updateById(task);
        } else {
            plannedRepo.insert(task);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "保存成功");
        return result;
    }
    
    // ==================== 预测维修任务 ====================
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> predictedList(Integer page, Integer size, String aircraftNumber) {
        QueryWrapper<PredictedMaintenanceTask> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null) wrapper.eq("aircraft_number", aircraftNumber);
        wrapper.orderByDesc("csair_release_date");
        Page<PredictedMaintenanceTask> result = predictedRepo.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("data", result.getRecords());
        map.put("total", result.getTotal());
        return map;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> savePredicted(PredictedMaintenanceTask task) {
        if (task.getId() == null) {
            task.setCreatedAt(new Date());
        }
        task.setUpdatedAt(new Date());
        if (task.getId() != null) {
            predictedRepo.updateById(task);
        } else {
            predictedRepo.insert(task);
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
    public Map<String, Object> deletePredicted(Long id) {
        predictedRepo.deleteById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "删除成功");
        return result;
    }

    @Override
    public Map<String, Object> batchDeletePredicted(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "请选择要删除的记录");
            return result;
        }
        predictedRepo.deleteBatchIds(ids);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "成功删除" + ids.size() + "条记录");
        return result;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> importPredicted(MultipartFile file) throws Exception {
        InputStream is = file.getInputStream();
        Workbook workbook = new XSSFWorkbook(is);
        Sheet sheet = workbook.getSheetAt(0);
        List<PredictedMaintenanceTask> list = new ArrayList<>();
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            
            PredictedMaintenanceTask task = new PredictedMaintenanceTask();
            task.setWorkCardCommandNumber(getCellValue(row.getCell(0)));
            task.setAircraftModel(getCellValue(row.getCell(1)));
            task.setAircraftNumber(getCellValue(row.getCell(2)));
            task.setCsairReleaseDate(getCellDateValue(row.getCell(3)));
            task.setEstimatedManHours(parseBigDecimal(getCellValue(row.getCell(4))));
            task.setTaskType(getCellValue(row.getCell(5)));
            task.setCreatedAt(new Date());
            task.setUpdatedAt(new Date());
            list.add(task);
        }
        batchInsertPredicted(list);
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
    public void exportPredicted(String aircraftNumber, HttpServletResponse response) throws Exception {
        QueryWrapper<PredictedMaintenanceTask> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null && !aircraftNumber.isEmpty()) {
            wrapper.eq("aircraft_number", aircraftNumber);
        }
        List<PredictedMaintenanceTask> list = predictedRepo.selectList(wrapper);
        
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("预测维修任务");
        String[] headers = {"工卡指令号", "机型", "飞机号", "南航发布日期", "预计工时", "任务类型"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }
        
        for (int i = 0; i < list.size(); i++) {
            PredictedMaintenanceTask task = list.get(i);
            Row row = sheet.createRow(i + 1);
            row.createCell(0).setCellValue(task.getWorkCardCommandNumber());
            row.createCell(1).setCellValue(task.getAircraftModel());
            row.createCell(2).setCellValue(task.getAircraftNumber());
            if (task.getCsairReleaseDate() != null) {
                row.createCell(3).setCellValue(task.getCsairReleaseDate());
            }
            if (task.getEstimatedManHours() != null) {
                row.createCell(4).setCellValue(task.getEstimatedManHours().doubleValue());
            }
            row.createCell(5).setCellValue(task.getTaskType());
        }
        
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment;filename=predicted_maintenance_task.xlsx");
        workbook.write(response.getOutputStream());
        workbook.close();
    }
    /**
     * 批量插入数据
     * @param recordList 数据列表
     */
    private void batchInsertPredicted(List<PredictedMaintenanceTask> recordList) {
        if (recordList == null || recordList.isEmpty()) return;
        predictedRepo.insertList(recordList);
    }
    // ==================== 一类非例行任务 ====================
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> type1List(Integer page, Integer size, String aircraftNumber) {
        QueryWrapper<TypeOneNonRoutineTask> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null) wrapper.eq("aircraft_number", aircraftNumber);
        wrapper.orderByDesc("csair_release_date");
        Page<TypeOneNonRoutineTask> result = type1Repo.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("data", result.getRecords());
        map.put("total", result.getTotal());
        return map;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> saveType1(TypeOneNonRoutineTask task) {
        if (task.getId() == null) {
            task.setCreatedAt(new Date());
        }
        task.setUpdatedAt(new Date());
        if (task.getId() != null) {
            type1Repo.updateById(task);
        } else {
            type1Repo.insert(task);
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
    public Map<String, Object> deleteType1(Long id) {
        type1Repo.deleteById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "删除成功");
        return result;
    }

    @Override
    public Map<String, Object> batchDeleteType1(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "请选择要删除的记录");
            return result;
        }
        type1Repo.deleteBatchIds(ids);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "成功删除" + ids.size() + "条记录");
        return result;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> importType1(MultipartFile file) throws Exception {
        InputStream is = file.getInputStream();
        Workbook workbook = new XSSFWorkbook(is);
        Sheet sheet = workbook.getSheetAt(0);
        List<TypeOneNonRoutineTask> list = new ArrayList<>();
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            
            TypeOneNonRoutineTask task = new TypeOneNonRoutineTask();
            task.setWorkCardCommandNumber(getCellValue(row.getCell(0)));
            task.setAircraftModel(getCellValue(row.getCell(1)));
            task.setAircraftNumber(getCellValue(row.getCell(2)));
            task.setCsairReleaseDate(getCellDateValue(row.getCell(3)));
            task.setEstimatedManHours(parseBigDecimal(getCellValue(row.getCell(4))));
            task.setCreatedAt(new Date());
            task.setUpdatedAt(new Date());
            list.add(task);
            type1Repo.insert(task);
        }
        batchInsertType1(list);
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
    public void exportType1(String aircraftNumber, HttpServletResponse response) throws Exception {
        QueryWrapper<TypeOneNonRoutineTask> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null && !aircraftNumber.isEmpty()) {
            wrapper.eq("aircraft_number", aircraftNumber);
        }
        List<TypeOneNonRoutineTask> list = type1Repo.selectList(wrapper);
        
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("一类非例行任务");
        String[] headers = {"工卡指令号", "机型", "飞机号", "南航发布时间", "预计工时"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }
        
        for (int i = 0; i < list.size(); i++) {
            TypeOneNonRoutineTask task = list.get(i);
            Row row = sheet.createRow(i + 1);
            row.createCell(0).setCellValue(task.getWorkCardCommandNumber());
            row.createCell(1).setCellValue(task.getAircraftModel());
            row.createCell(2).setCellValue(task.getAircraftNumber());
            if (task.getCsairReleaseDate() != null) {
                row.createCell(3).setCellValue(task.getCsairReleaseDate());
            }
            if (task.getEstimatedManHours() != null) {
                row.createCell(4).setCellValue(task.getEstimatedManHours().doubleValue());
            }
        }
        
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment;filename=type1_non_routine_task.xlsx");
        workbook.write(response.getOutputStream());
        workbook.close();
    }
    /**
     * 批量插入数据
     * @param recordList 数据列表
     */
    private void batchInsertType1(List<TypeOneNonRoutineTask> recordList) {
        if (recordList == null || recordList.isEmpty()) return;
        type1Repo.insertList(recordList);
    }
    // ==================== 二类非例行任务 ====================
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> type2List(Integer page, Integer size, String aircraftNumber) {
        QueryWrapper<TypeTwoNonRoutineTask> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null) wrapper.eq("aircraft_number", aircraftNumber);
        wrapper.orderByDesc("csair_release_date");
        Page<TypeTwoNonRoutineTask> result = type2Repo.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("data", result.getRecords());
        map.put("total", result.getTotal());
        return map;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> saveType2(TypeTwoNonRoutineTask task) {
        if (task.getId() == null) {
            task.setCreatedAt(new Date());
        }
        task.setUpdatedAt(new Date());
        if (task.getId() != null) {
            type2Repo.updateById(task);
        } else {
            type2Repo.insert(task);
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
    public Map<String, Object> deleteType2(Long id) {
        type2Repo.deleteById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "删除成功");
        return result;
    }

    @Override
    public Map<String, Object> batchDeleteType2(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "请选择要删除的记录");
            return result;
        }
        type2Repo.deleteBatchIds(ids);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "成功删除" + ids.size() + "条记录");
        return result;
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, Object> importType2(MultipartFile file) throws Exception {
        InputStream is = file.getInputStream();
        Workbook workbook = new XSSFWorkbook(is);
        Sheet sheet = workbook.getSheetAt(0);
        List<TypeTwoNonRoutineTask> list = new ArrayList<>();
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            
            TypeTwoNonRoutineTask task = new TypeTwoNonRoutineTask();
            task.setWorkCardCommandNumber(getCellValue(row.getCell(0)));
            task.setAircraftModel(getCellValue(row.getCell(1)));
            task.setAircraftNumber(getCellValue(row.getCell(2)));
            task.setCsairReleaseDate(getCellDateValue(row.getCell(3)));
            task.setEstimatedDeadlineManHours(parseBigDecimal(getCellValue(row.getCell(4))));
            task.setCreatedAt(new Date());
            task.setUpdatedAt(new Date());
            list.add(task);
        }
        batchInsertType2(list);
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
    public void exportType2(String aircraftNumber, HttpServletResponse response) throws Exception {
        QueryWrapper<TypeTwoNonRoutineTask> wrapper = new QueryWrapper<>();
        if (aircraftNumber != null && !aircraftNumber.isEmpty()) {
            wrapper.eq("aircraft_number", aircraftNumber);
        }
        List<TypeTwoNonRoutineTask> list = type2Repo.selectList(wrapper);
        
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("二类非例行任务");
        String[] headers = {"工卡指令号", "机型", "飞机号", "南航发布时间", "计划到限预计工时"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }
        
        for (int i = 0; i < list.size(); i++) {
            TypeTwoNonRoutineTask task = list.get(i);
            Row row = sheet.createRow(i + 1);
            row.createCell(0).setCellValue(task.getWorkCardCommandNumber());
            row.createCell(1).setCellValue(task.getAircraftModel());
            row.createCell(2).setCellValue(task.getAircraftNumber());
            if (task.getCsairReleaseDate() != null) {
                row.createCell(3).setCellValue(task.getCsairReleaseDate());
            }
            if (task.getEstimatedDeadlineManHours() != null) {
                row.createCell(4).setCellValue(task.getEstimatedDeadlineManHours().doubleValue());
            }
        }
        
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment;filename=type2_non_routine_task.xlsx");
        workbook.write(response.getOutputStream());
        workbook.close();
    }
    /**
     * 批量插入数据
     * @param recordList 数据列表
     */
    private void batchInsertType2(List<TypeTwoNonRoutineTask> recordList) {
        if (recordList == null || recordList.isEmpty()) return;
        type2Repo.insertList(recordList);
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
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getDateCellValue();
        }
        return null;
    }
    
    private BigDecimal parseBigDecimal(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            return new BigDecimal(value);
        } catch (Exception e) {
            return null;
        }
    }

}
