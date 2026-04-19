package com.maintenance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("predicted_maintenance_task")
public class PredictedMaintenanceTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String workCardCommandNumber;
    private String aircraftModel;
    private String aircraftNumber;
    private Date csairReleaseDate;
    private BigDecimal estimatedManHours;
    private String taskType;
    private Date createdAt;
    private Date updatedAt;
}