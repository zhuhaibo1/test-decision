package com.maintenance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("fleet_initialization")
public class FleetInitialization {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String aircraftNumber;
    private BigDecimal lastACheckFlightHours;
    private Date lastFlightHours;
    private Date createdAt;
    private Date updatedAt;
}