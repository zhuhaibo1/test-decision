package com.maintenance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("maintenance_schedule")
public class MaintenanceSchedule {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String aircraftNumber;
    private Date windowStartTime;
    private Date windowEndTime;
    private BigDecimal estimatedManHours;
    private String maintenanceBase;
    private String workCardNumber;
    private String workCardCommandNumber;
    private Date releaseDate;
    private Date deadlineDate;
    private String taskType;
    private Date createdAt;
    private Date updatedAt;
}