package com.maintenance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("dynamic_planning_settings")
public class DynamicPlanningSettings {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer arrangeMaintenanceDays;
    private BigDecimal minMaintenanceWindowHours;
    private BigDecimal totalTaskHoursPerWindow;
    private Integer maxExecutableTasks;
    private Date createdAt;
    private Date updatedAt;
}