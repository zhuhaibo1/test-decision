package com.maintenance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("type_one_non_routine_task")
public class TypeOneNonRoutineTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String workCardCommandNumber;
    private String aircraftModel;
    private String aircraftNumber;
    private Date csairReleaseDate;
    private BigDecimal estimatedManHours;
    private Date createdAt;
    private Date updatedAt;
}