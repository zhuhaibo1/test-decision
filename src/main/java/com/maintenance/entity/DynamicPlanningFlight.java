package com.maintenance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("dynamic_planning_flight")
public class DynamicPlanningFlight {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String flightNumber;
    private Date flightDate;
    private String departureAirport;
    private String arrivalAirport;
    private String baseStation;
    private String aircraftNumber;
    private Date plannedDepartureTime;
    private Date plannedArrivalTime;
    private Date createdAt;
    private Date updatedAt;
}