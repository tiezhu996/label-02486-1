-- ================================================
-- 宿舍管理系统 - 数据库初始化脚本
-- ================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS dormitory_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE dormitory_db;

-- ----------------------------
-- 系统用户表
-- ----------------------------
DROP TABLE IF EXISTS operation_log;
DROP TABLE IF EXISTS hygiene_inspection;
DROP TABLE IF EXISTS night_check_detail;
DROP TABLE IF EXISTS night_check;
DROP TABLE IF EXISTS repair_request;
DROP TABLE IF EXISTS fee;
DROP TABLE IF EXISTS student;
DROP TABLE IF EXISTS room;
DROP TABLE IF EXISTS building;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    role VARCHAR(20) NOT NULL COMMENT '角色: ADMIN/STUDENT/MAINTENANCE',
    phone VARCHAR(20) COMMENT '手机号',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-启用 0-禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- ----------------------------
-- 楼栋表
-- ----------------------------
CREATE TABLE building (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '楼栋名称',
    floors INT NOT NULL COMMENT '楼层数',
    description VARCHAR(200) COMMENT '描述',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='楼栋表';

-- ----------------------------
-- 宿舍房间表
-- ----------------------------
CREATE TABLE room (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    building_id BIGINT NOT NULL COMMENT '所属楼栋ID',
    floor INT NOT NULL COMMENT '楼层',
    room_number VARCHAR(20) NOT NULL COMMENT '房间号',
    capacity INT NOT NULL DEFAULT 4 COMMENT '容纳人数',
    current_count INT NOT NULL DEFAULT 0 COMMENT '当前入住人数',
    status VARCHAR(20) DEFAULT 'AVAILABLE' COMMENT '状态: AVAILABLE/FULL/MAINTENANCE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (building_id) REFERENCES building(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宿舍房间表';

-- ----------------------------
-- 学生信息表
-- ----------------------------
CREATE TABLE student (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT COMMENT '关联用户ID',
    student_no VARCHAR(20) NOT NULL UNIQUE COMMENT '学号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender VARCHAR(10) COMMENT '性别',
    grade VARCHAR(20) COMMENT '年级',
    major VARCHAR(50) COMMENT '专业',
    class_name VARCHAR(50) COMMENT '班级',
    phone VARCHAR(20) COMMENT '手机号',
    room_id BIGINT COMMENT '宿舍房间ID',
    check_in_date DATE COMMENT '入住日期',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE SET NULL,
    FOREIGN KEY (room_id) REFERENCES room(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生信息表';

-- ----------------------------
-- 住宿费用表
-- ----------------------------
CREATE TABLE fee (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL COMMENT '学生ID',
    room_id BIGINT COMMENT '房间ID',
    amount DECIMAL(10,2) NOT NULL COMMENT '金额',
    fee_type VARCHAR(20) NOT NULL COMMENT '费用类型: ACCOMMODATION/UTILITY/OTHER',
    status VARCHAR(20) DEFAULT 'UNPAID' COMMENT '状态: UNPAID/PAID/OVERDUE',
    semester VARCHAR(30) COMMENT '学期',
    description VARCHAR(200) COMMENT '说明',
    due_date DATETIME COMMENT '缴费截止日期',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    paid_at DATETIME COMMENT '支付时间',
    overdue_at DATETIME COMMENT '标记逾期时间',
    FOREIGN KEY (student_id) REFERENCES student(id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES room(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='住宿费用表';

-- ----------------------------
-- 维修报修表
-- ----------------------------
CREATE TABLE repair_request (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL COMMENT '报修学生ID',
    room_id BIGINT NOT NULL COMMENT '房间ID',
    title VARCHAR(100) NOT NULL COMMENT '报修标题',
    description TEXT COMMENT '问题描述',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态: PENDING/ASSIGNED/IN_PROGRESS/COMPLETED/REJECTED',
    maintenance_user_id BIGINT COMMENT '维修人员ID',
    priority VARCHAR(10) DEFAULT 'NORMAL' COMMENT '优先级: LOW/NORMAL/HIGH/URGENT',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    assigned_at DATETIME COMMENT '分配时间',
    completed_at DATETIME COMMENT '完成时间',
    feedback TEXT COMMENT '维修反馈',
    rating INT COMMENT '评分 1-5',
    FOREIGN KEY (student_id) REFERENCES student(id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES room(id) ON DELETE CASCADE,
    FOREIGN KEY (maintenance_user_id) REFERENCES sys_user(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修报修表';

-- ----------------------------
-- 查寝记录表
-- ----------------------------
CREATE TABLE night_check (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    building_id BIGINT NOT NULL COMMENT '楼栋ID',
    check_date DATE NOT NULL COMMENT '查寝日期',
    checker_id BIGINT NOT NULL COMMENT '检查人ID',
    remark VARCHAR(200) COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (building_id) REFERENCES building(id) ON DELETE CASCADE,
    FOREIGN KEY (checker_id) REFERENCES sys_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='查寝记录表';

-- ----------------------------
-- 查寝明细表
-- ----------------------------
CREATE TABLE night_check_detail (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    night_check_id BIGINT NOT NULL COMMENT '查寝记录ID',
    room_id BIGINT NOT NULL COMMENT '房间ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    status VARCHAR(20) NOT NULL COMMENT '状态: PRESENT/ABSENT/LATE/LEAVE',
    remark VARCHAR(200) COMMENT '备注',
    FOREIGN KEY (night_check_id) REFERENCES night_check(id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES room(id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES student(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='查寝明细表';

-- ----------------------------
-- 卫生检查表
-- ----------------------------
CREATE TABLE hygiene_inspection (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_id BIGINT NOT NULL COMMENT '房间ID',
    inspector_id BIGINT NOT NULL COMMENT '检查人ID',
    check_date DATE NOT NULL COMMENT '检查日期',
    score INT NOT NULL COMMENT '总分 0-100',
    cleanliness INT COMMENT '整洁度 0-25',
    tidiness INT COMMENT '物品摆放 0-25',
    ventilation INT COMMENT '通风情况 0-25',
    safety INT COMMENT '安全卫生 0-25',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (room_id) REFERENCES room(id) ON DELETE CASCADE,
    FOREIGN KEY (inspector_id) REFERENCES sys_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='卫生检查表';

-- ----------------------------
-- 操作日志表
-- ----------------------------
CREATE TABLE operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT COMMENT '操作人ID',
    username VARCHAR(50) COMMENT '操作人用户名',
    operation VARCHAR(100) COMMENT '操作类型',
    module VARCHAR(50) COMMENT '功能模块',
    detail TEXT COMMENT '操作详情',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ================================================
-- 初始化数据
-- ================================================

-- 系统用户（密码为 SHA-256 哈希，明文 123456 的哈希值）
INSERT INTO sys_user (username, password, real_name, role, phone, status) VALUES
('admin', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '系统管理员', 'ADMIN', '13800000000', 1),
('student1', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '张三', 'STUDENT', '13800000001', 1),
('student2', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '李四', 'STUDENT', '13800000002', 1),
('maintenance1', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '王师傅', 'MAINTENANCE', '13800000003', 1);

-- 楼栋
INSERT INTO building (name, floors, description) VALUES
('1号楼', 6, '男生宿舍楼A区'),
('2号楼', 6, '男生宿舍楼B区'),
('3号楼', 5, '女生宿舍楼');

-- 宿舍房间
INSERT INTO room (building_id, floor, room_number, capacity, current_count, status) VALUES
(1, 1, '101', 4, 2, 'AVAILABLE'),
(1, 1, '102', 4, 0, 'AVAILABLE'),
(1, 2, '201', 4, 0, 'AVAILABLE'),
(1, 2, '202', 6, 0, 'AVAILABLE'),
(2, 1, '101', 4, 0, 'AVAILABLE'),
(2, 1, '102', 4, 0, 'MAINTENANCE'),
(3, 1, '101', 4, 0, 'AVAILABLE'),
(3, 1, '102', 4, 0, 'AVAILABLE');

-- 学生
INSERT INTO student (user_id, student_no, name, gender, grade, major, class_name, phone, room_id, check_in_date) VALUES
(2, '2024001', '张三', '男', '2024', '计算机科学与技术', '计科2401班', '13800000001', 1, '2024-09-01'),
(3, '2024002', '李四', '男', '2024', '软件工程', '软工2401班', '13800000002', 1, '2024-09-01');

-- 住宿费用
INSERT INTO fee (student_id, room_id, amount, fee_type, status, semester, description, due_date) VALUES
(1, 1, 1200.00, 'ACCOMMODATION', 'PAID', '2024-2025-1', '2024年秋季学期住宿费', '2024-09-30 23:59:59'),
(1, 1, 200.00, 'UTILITY', 'UNPAID', '2024-2025-1', '2024年秋季学期水电费（已过期待标记逾期）', '2024-10-31 23:59:59'),
(2, 1, 1200.00, 'ACCOMMODATION', 'UNPAID', '2024-2025-1', '2024年秋季学期住宿费（已过期待标记逾期）', '2024-11-30 23:59:59');

-- 维修报修
INSERT INTO repair_request (student_id, room_id, title, description, status, priority) VALUES
(1, 1, '水龙头漏水', '洗手间水龙头一直滴水，请尽快维修', 'PENDING', 'HIGH'),
(2, 1, '灯管不亮', '宿舍主灯不亮，影响正常使用', 'PENDING', 'NORMAL');

-- 操作日志
INSERT INTO operation_log (user_id, username, operation, module, detail) VALUES
(1, 'admin', '系统初始化', '系统管理', '系统初始化完成，创建默认管理员账号');
