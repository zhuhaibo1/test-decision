package com.maintenance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("a_check_plan_settings")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ACheckPlanSettings {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer taskReleaseAdvanceDays;
    private BigDecimal avgDailyFlightHours;
    private BigDecimal avgDailyFlightCycles;
    @JsonProperty("aCheckInterval")
    private Integer aCheckInterval;
    private Integer simulationPeriod;
    private Integer simulationYears;
    private Date createdAt;
    private Date updatedAt;
}