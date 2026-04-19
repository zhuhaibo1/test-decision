package com.maintenance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("gantt_chart_data")
public class GanttChartData {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String aircraftNumber;
    private String taskType;
    private Date startDate;
    private Date endDate;
    private Date createdAt;
    private Date updatedAt;
}