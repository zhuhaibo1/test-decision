package com.maintenance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("flight_schedule")
public class FlightSchedule {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String carrier;
    private String flightNumber;
    private Date flightDate;
    private String departureAirport;
    private String arrivalAirport;
    private String baseStation;
    private String aircraftModel;
    private Date plannedDepartureTime;
    private Date plannedArrivalTime;
    private String flightType;
    private String flightStatus;
    private String aircraftNumber;
    private String authorizedAircraftModel;
    private Date estimatedDepartureTime;
    private Date estimatedArrivalTime;
    private Date actualDepartureTime;
    private Date actualArrivalTime;
    private Date createdAt;
    private Date updatedAt;
}