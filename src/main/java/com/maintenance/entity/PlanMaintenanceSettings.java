package com.maintenance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("plan_maintenance_settings")
public class PlanMaintenanceSettings {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer taskReleaseAdvanceDays;
    private BigDecimal avgDailyUtilizationH;
    private BigDecimal avgDailyUtilizationC;
    private Date createdAt;
    private Date updatedAt;
}