package com.maintenance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("type_two_non_routine_task")
public class TypeTwoNonRoutineTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String workCardCommandNumber;
    private String aircraftModel;
    private String aircraftNumber;
    private Date csairReleaseDate;
    private BigDecimal estimatedDeadlineManHours;
    private Date createdAt;
    private Date updatedAt;
}