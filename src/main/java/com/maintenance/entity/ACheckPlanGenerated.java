package com.maintenance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("a_check_plan_generated")
public class ACheckPlanGenerated {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String aircraftNumber;
    private Date advanceReleaseDate;
    private Date plannedExecutionDate;
    private String workCardNumber;
    private BigDecimal totalManHours;
    private Date createdAt;
    private Date updatedAt;
}