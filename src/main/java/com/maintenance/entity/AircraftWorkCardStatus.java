package com.maintenance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("aircraft_work_card_status")
public class AircraftWorkCardStatus {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String aircraftNumber;
    private String taskType;
    private String workCardNumber;
    private String workCardTitle;
    private BigDecimal originalFhInterval;
    private Integer originalFcInterval;
    private Integer originalDyInterval;
    private Date lastCompletionTimeFh;
    private Date lastCompletionTimeFc;
    private Date lastCompletionTimeDy;
    private BigDecimal manHours;
    private Integer isCompleted;
    private Date completionTime;
    private Date createdAt;
    private Date updatedAt;
}