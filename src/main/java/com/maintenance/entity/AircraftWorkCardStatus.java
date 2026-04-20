package com.maintenance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 飞机工卡状态实体类
 * 用于记录飞机各工卡的执行状态和完成情况
 */
@Data
@TableName("aircraft_work_card_status")
public class AircraftWorkCardStatus {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 飞机号
     */
    private String aircraftNumber;

    /**
     * 任务类型
     */
    private String taskType;

    /**
     * 工卡号
     */
    private String workCardNumber;

    /**
     * 工卡标题
     */
    private String workCardTitle;

    /**
     * 原始飞行小时间隔
     */
    private BigDecimal originalFhInterval;

    /**
     * 原始飞行循环间隔
     */
    private String originalFcInterval;

    /**
     * 原始日历日期间隔
     */
    private String originalDyInterval;

    /**
     * 上次完成时间（飞行小时）
     */
    private String lastCompletionTimeFh;

    /**
     * 上次完成时间（飞行循环）
     */
    private String lastCompletionTimeFc;

    /**
     * 上次完成时间（日历日）
     */
    private String lastCompletionTimeDy;

    /**
     * 工时
     */
    private BigDecimal manHours;

    /**
     * 是否完成（0-未完成，1-已完成）
     */
    private Integer isCompleted;

    /**
     * 完成时间
     */
    private Date completionTime;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
}