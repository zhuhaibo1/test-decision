-- 维修决策系统数据库表结构
-- 创建数据库
CREATE DATABASE IF NOT EXISTS maintenance_decision CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE maintenance_decision;

-- 1. 航班计划表 (A检计划管理-航班计划, 计划维修需求管理-航班计划)
CREATE TABLE IF NOT EXISTS flight_schedule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    carrier VARCHAR(100) COMMENT '营运人',
    flight_number VARCHAR(50) COMMENT '航班号',
    flight_date DATE COMMENT '航班日期',
    departure_airport VARCHAR(10) COMMENT '起飞机场',
    arrival_airport VARCHAR(10) COMMENT '到达机场',
    base_station VARCHAR(50) COMMENT '运营基地',
    aircraft_model VARCHAR(50) COMMENT '排版机型',
    planned_departure_time DATETIME COMMENT '计划起飞时间',
    planned_arrival_time DATETIME COMMENT '计划到达时间',
    flight_type VARCHAR(20) COMMENT '航班类型',
    flight_status VARCHAR(20) COMMENT '航班状态',
    aircraft_number VARCHAR(50) COMMENT '飞机号',
    authorized_aircraft_model VARCHAR(50) COMMENT '能力授权机型',
    estimated_departure_time DATETIME COMMENT '预计起飞时间',
    estimated_arrival_time DATETIME COMMENT '预计到达时间',
    actual_departure_time DATETIME COMMENT '实际起飞时间',
    actual_arrival_time DATETIME COMMENT '实际到达时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_aircraft_number (aircraft_number),
    INDEX idx_flight_date (flight_date),
    INDEX idx_flight_number (flight_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='航班计划表';

-- 2. 机队初始化表 (A检计划管理-机队初始化)
CREATE TABLE IF NOT EXISTS fleet_initialization (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    aircraft_number VARCHAR(50) COMMENT '飞机号' NOT NULL,
    last_a_check_flight_hours DECIMAL(10,2) COMMENT '上次A检经过时间(飞行小时)',
    last_flight_hours DATETIME COMMENT '上次飞行时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_aircraft_number (aircraft_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='机队初始化表';

-- 3. A检计划设置表 (A检计划管理-A检计划生成)
CREATE TABLE IF NOT EXISTS a_check_plan_settings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_release_advance_days INT COMMENT '任务提前发布时间(天)' DEFAULT 30,
    avg_daily_flight_hours DECIMAL(10,2) COMMENT '平均日飞行小时',
    avg_daily_flight_cycles DECIMAL(10,2) COMMENT '平均日飞行循环',
    a_check_interval INT COMMENT 'A检间隔',
    simulation_period INT COMMENT '仿真周期(天)',
    simulation_years INT COMMENT '仿真年限',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='A检计划设置表';

-- 4. A检计划生成记录表 (A检计划管理-A检计划生成结果)
CREATE TABLE IF NOT EXISTS a_check_plan_generated (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    aircraft_number VARCHAR(50) COMMENT '飞机号',
    advance_release_date DATE COMMENT '提前发布日、期',
    planned_execution_date DATE COMMENT '计划执行日期',
    work_card_number TEXT COMMENT '工卡编号',
    total_man_hours DECIMAL(10,2) COMMENT '总工时',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_aircraft_number (aircraft_number),
    INDEX idx_planned_execution_date (planned_execution_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='A检计划生成记录表';

-- 5. 飞机工卡状态表 (计划维修需求管理-飞机工卡状态)
CREATE TABLE IF NOT EXISTS aircraft_work_card_status (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    aircraft_number VARCHAR(50) COMMENT '飞机号',
    task_type VARCHAR(50) COMMENT '任务类型',
    work_card_number VARCHAR(50) COMMENT '工卡编号',
    work_card_title VARCHAR(200) COMMENT '工卡标题',
    original_fh_interval VARCHAR(50) COMMENT '原始FH间隙',
    original_fc_interval VARCHAR(50) COMMENT '原始FC间隙',
    original_dy_interval VARCHAR(50) COMMENT '原始DY间隙',
    last_completion_time_fh VARCHAR(50) COMMENT '上次完成时间FH',
    last_completion_time_fc VARCHAR(50) COMMENT '上次完成时间FC',
    last_completion_time_dy VARCHAR(50) COMMENT '上次完成时间DY',
    man_hours DECIMAL(10,2) COMMENT '工时',
    is_completed TINYINT DEFAULT 0 COMMENT '是否完成(0:未完成,1:已完成)',
    completion_time DATETIME COMMENT '完成时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_aircraft_number (aircraft_number),
    INDEX idx_work_card_number (work_card_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='飞机工卡状态表';

-- 6. 计划维修方案设置表 (计划维修需求管理-计划维修方案生成)
CREATE TABLE IF NOT EXISTS plan_maintenance_settings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_release_advance_days INT COMMENT '任务提前发布时间(天)' DEFAULT 30,
    avg_daily_utilization_h DECIMAL(10,2) COMMENT '平均日利用率h',
    avg_daily_utilization_c DECIMAL(10,2) COMMENT '平均日利用率c',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计划维修方案设置表';

-- 7. 计划维修方案生成记录表 (计划维修需求管理-计划维修方案生成结果)
CREATE TABLE IF NOT EXISTS plan_maintenance_generated (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    aircraft_number VARCHAR(50) COMMENT '飞机编号',
    release_date DATE COMMENT '公布日期',
    deadline_date DATE COMMENT '维修截止日期',
    work_card_number VARCHAR(50) COMMENT '工卡编号',
    man_hours DECIMAL(10,2) COMMENT '工时',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_aircraft_number (aircraft_number),
    INDEX idx_deadline_date (deadline_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计划维修方案生成记录表';

-- 8. 计划维修任务表 (机队维修任务管理-计划维修任务)
CREATE TABLE IF NOT EXISTS planned_maintenance_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    aircraft_number VARCHAR(50) COMMENT '飞机号',
    work_card_number VARCHAR(50) COMMENT '工卡号',
    work_card_command_number VARCHAR(50) COMMENT '工卡指令号',
    unique_id VARCHAR(50) COMMENT '唯一识别号',
    task_type VARCHAR(50) COMMENT '任务类型',
    release_date DATE COMMENT '发布日期',
    deadline_date DATE COMMENT '截止日期',
    is_completed TINYINT DEFAULT 0 COMMENT '是否完成(0:未完成,1:已完成)',
    actual_completion_time DATETIME COMMENT '实际完成时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_aircraft_number (aircraft_number),
    INDEX idx_work_card_number (work_card_number),
    INDEX idx_deadline_date (deadline_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计划维修任务表';

-- 9. 预测维修任务表 (机队维修任务管理-预测维修任务)
CREATE TABLE IF NOT EXISTS predicted_maintenance_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    work_card_command_number VARCHAR(50) COMMENT '工卡指令号',
    aircraft_model VARCHAR(50) COMMENT '机型',
    aircraft_number VARCHAR(50) COMMENT '飞机号',
    csair_release_date DATE COMMENT '南航发布日期',
    estimated_man_hours DECIMAL(10,2) COMMENT '预计工时',
    task_type VARCHAR(50) COMMENT '任务类型',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_aircraft_number (aircraft_number),
    INDEX idx_work_card_command_number (work_card_command_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预测维修任务表';

-- 10. 一类非例行任务表 (机队维修任务管理-一类非例行任务)
CREATE TABLE IF NOT EXISTS type_one_non_routine_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    work_card_command_number VARCHAR(50) COMMENT '工卡指令号',
    aircraft_model VARCHAR(50) COMMENT '机型',
    aircraft_number VARCHAR(50) COMMENT '飞机号',
    csair_release_date DATE COMMENT '南航发布时间',
    estimated_man_hours DECIMAL(10,2) COMMENT '预计工时',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_aircraft_number (aircraft_number),
    INDEX idx_work_card_command_number (work_card_command_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='一类非例行任务表';

-- 11. 二类非例行任务表 (机队维修任务管理-二类非例行任务)
CREATE TABLE IF NOT EXISTS type_two_non_routine_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    work_card_command_number VARCHAR(50) COMMENT '工卡指令号',
    aircraft_model VARCHAR(50) COMMENT '机型',
    aircraft_number VARCHAR(50) COMMENT '飞机号',
    csair_release_date DATE COMMENT '南航发布时间',
    estimated_deadline_man_hours DECIMAL(10,2) COMMENT '计划到限预计工时',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_aircraft_number (aircraft_number),
    INDEX idx_work_card_command_number (work_card_command_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='二类非例行任务表';

-- 12. 动态规划设置表 (机队生产方案动态规划)
CREATE TABLE IF NOT EXISTS dynamic_planning_settings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    arrange_maintenance_days INT COMMENT '提取安排维修任务时间(天)' DEFAULT 7,
    min_maintenance_window_hours DECIMAL(10,2) COMMENT '最小可维修窗口时间(小时)',
    total_task_hours_per_window DECIMAL(10,2) COMMENT '区间内安排总任务工时/可维修窗口时间长度',
    max_executable_tasks INT COMMENT '窗口时间可执行任务数量上限',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动态规划设置表';

-- 13. 动态规划航班表 (机队生产方案动态规划-查询)
CREATE TABLE IF NOT EXISTS dynamic_planning_flight (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    carrier VARCHAR(100) COMMENT '营运人',
    flight_number VARCHAR(200) COMMENT '航班号',
    flight_date DATE COMMENT '航班日期',
    departure_airport VARCHAR(200) COMMENT '起飞机场',
    arrival_airport VARCHAR(200) COMMENT '到达机场',
    base_station VARCHAR(200) COMMENT '运营基地',
    aircraft_model VARCHAR(200) COMMENT '排班机型',
    planned_departure_time DATETIME COMMENT '计划起飞时间',
    planned_arrival_time DATETIME COMMENT '计划到达时间',
    flight_type VARCHAR(200) COMMENT '航班类型',
    flight_status VARCHAR(20) COMMENT '航班状态',
    aircraft_number VARCHAR(50) COMMENT '飞机号',
    authorized_aircraft_model VARCHAR(50) COMMENT '能力授权机型',
    estimated_departure_time TIMESTAMP COMMENT '预计起飞时间',
    estimated_arrival_time TIMESTAMP COMMENT '预计到达时间',
    actual_departure_time TIMESTAMP COMMENT '实际起飞时间',
    actual_arrival_time TIMESTAMP COMMENT '实际到达时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_aircraft_number (aircraft_number),
    INDEX idx_flight_date (flight_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动态规划���班���';

-- 14. 维修方案展示表 (机队维修方案展示-调度)
CREATE TABLE IF NOT EXISTS maintenance_schedule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    aircraft_number VARCHAR(50) COMMENT '飞机号',
    window_start_time DATETIME COMMENT '可维修窗口开始时间',
    window_end_time DATETIME COMMENT '可维修窗口结束时间',
    estimated_man_hours DECIMAL(10,2) COMMENT '预计工时',
    maintenance_base VARCHAR(50) COMMENT '维修基地',
    work_card_number VARCHAR(50) COMMENT '工卡号',
    work_card_command_number VARCHAR(50) COMMENT '工卡指令号',
    release_date DATE COMMENT '发布日期',
    deadline_date DATE COMMENT '截止日期',
    task_type VARCHAR(50) COMMENT '任务类型',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_aircraft_number (aircraft_number),
    INDEX idx_window_start_time (window_start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修方案展示表';

-- 15. 完成任务记录表 (完成任务记录)
CREATE TABLE IF NOT EXISTS task_completion_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    aircraft_number VARCHAR(50) COMMENT '飞机号',
    work_card_number VARCHAR(50) COMMENT '工卡号',
    work_card_command_number VARCHAR(50) COMMENT '工卡指令号',
    unique_id VARCHAR(50) COMMENT '唯一识别号',
    task_type VARCHAR(50) COMMENT '任务类型',
    release_date DATE COMMENT '发布日期',
    deadline_date DATE COMMENT '截止日期',
    is_completed TINYINT DEFAULT 0 COMMENT '是否完成(0:未完成,1:已完成)',
    actual_completion_time DATETIME COMMENT '实际完成时间',
    completed_by VARCHAR(100) COMMENT '完成人签名',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_aircraft_number (aircraft_number),
    INDEX idx_is_completed (is_completed)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='完成任务记录表';

-- 16. 甘特图数据表 (机队维修方案展示-甘特图)
CREATE TABLE IF NOT EXISTS gantt_chart_data (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    aircraft_number VARCHAR(50) COMMENT '飞机号',
    task_type VARCHAR(50) COMMENT '任务类型(飞行任务/EOMP任务/预测任务/一类非例行任务/二类非例行任务)',
    start_date DATETIME COMMENT '开始时间',
    end_date DATETIME COMMENT '结束时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_aircraft_number (aircraft_number),
    INDEX idx_task_type (task_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='甘特图数据表';