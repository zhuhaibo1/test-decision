package com.maintenance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("task_completion_record")
public class TaskCompletionRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String aircraftNumber;
    private String workCardNumber;
    private String workCardCommandNumber;
    private String uniqueId;
    private String taskType;
    private Date releaseDate;
    private Date deadlineDate;
    private Integer isCompleted;
    private Date actualCompletionTime;
    private String completedBy;
    private Date createdAt;
    private Date updatedAt;
}