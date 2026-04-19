package com.maintenance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("plan_maintenance_generated")
public class PlanMaintenanceGenerated {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String aircraftNumber;
    private Date releaseDate;
    private Date deadlineDate;
    private String workCardNumber;
    private BigDecimal manHours;
    private Date createdAt;
    private Date updatedAt;
}