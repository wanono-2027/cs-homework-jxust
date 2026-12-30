-- ============================================================
-- 计算机学科在线作业系统 数据库建表脚本
-- 数据库：MySQL 8.0    字符集：utf8mb4
-- 说明：脚本可重复执行（先删后建），执行后需再执行 02_data.sql 导入测试数据
-- ============================================================

CREATE DATABASE IF NOT EXISTS `cs_homework`
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE `cs_homework`;

SET NAMES utf8mb4;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `announcement`;
DROP TABLE IF EXISTS `submission`;
DROP TABLE IF EXISTS `assignment`;
DROP TABLE IF EXISTS `course_clazz`;
DROP TABLE IF EXISTS `course`;
DROP TABLE IF EXISTS `sys_user`;
DROP TABLE IF EXISTS `clazz`;
DROP TABLE IF EXISTS `major`;
SET FOREIGN_KEY_CHECKS = 1;

-- 专业表
CREATE TABLE `major` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '专业编号',
    `code`        VARCHAR(20)  NOT NULL COMMENT '专业代码',
    `name`        VARCHAR(50)  NOT NULL COMMENT '专业名称',
    `college`     VARCHAR(50)  NOT NULL COMMENT '所属学院',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '专业简介',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_major_code` (`code`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '专业信息表';

-- 班级表
CREATE TABLE `clazz` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '班级编号',
    `code`        VARCHAR(30) NOT NULL COMMENT '班级编号',
    `name`        VARCHAR(50) NOT NULL COMMENT '班级名称',
    `major_id`    BIGINT      NOT NULL COMMENT '所属专业',
    `grade`       VARCHAR(10) NOT NULL COMMENT '年级',
    `counselor`   VARCHAR(50) DEFAULT NULL COMMENT '辅导员',
    `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_clazz_code` (`code`),
    KEY `idx_clazz_major` (`major_id`),
    CONSTRAINT `fk_clazz_major` FOREIGN KEY (`major_id`) REFERENCES `major` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '行政班级表';

-- 用户表（管理员/教师/学生）
CREATE TABLE `sys_user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户编号',
    `username`    VARCHAR(50)  NOT NULL COMMENT '登录账号',
    `password`    VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密后的密码',
    `real_name`   VARCHAR(50)  NOT NULL COMMENT '姓名',
    `role`        VARCHAR(20)  NOT NULL COMMENT '角色：ADMIN/TEACHER/STUDENT',
    `user_no`     VARCHAR(30)  DEFAULT NULL COMMENT '工号或学号',
    `email`       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `clazz_id`    BIGINT       DEFAULT NULL COMMENT '学生所属班级',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 正常，0 停用',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_username` (`username`),
    KEY `idx_user_role` (`role`),
    KEY `idx_user_clazz` (`clazz_id`),
    CONSTRAINT `fk_user_clazz` FOREIGN KEY (`clazz_id`) REFERENCES `clazz` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统用户表';

-- 课程表
CREATE TABLE `course` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '课程编号',
    `code`        VARCHAR(30) NOT NULL COMMENT '课程代码',
    `name`        VARCHAR(80) NOT NULL COMMENT '课程名称',
    `credit`      DOUBLE      NOT NULL COMMENT '学分',
    `hours`       INT         NOT NULL COMMENT '学时',
    `semester`    VARCHAR(30) NOT NULL COMMENT '开课学期',
    `teacher_id`  BIGINT      NOT NULL COMMENT '任课教师',
    `major_id`    BIGINT      DEFAULT NULL COMMENT '面向专业',
    `intro`       VARCHAR(500) DEFAULT NULL COMMENT '课程简介',
    `status`      TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：1 开课，0 停开',
    `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_course_code` (`code`),
    KEY `idx_course_teacher` (`teacher_id`),
    KEY `idx_course_major` (`major_id`),
    CONSTRAINT `fk_course_teacher` FOREIGN KEY (`teacher_id`) REFERENCES `sys_user` (`id`),
    CONSTRAINT `fk_course_major` FOREIGN KEY (`major_id`) REFERENCES `major` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '课程信息表';

-- 课程与班级的授课关系表
CREATE TABLE `course_clazz` (
    `id`        BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `course_id` BIGINT NOT NULL COMMENT '课程编号',
    `clazz_id`  BIGINT NOT NULL COMMENT '班级编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_course_clazz` (`course_id`, `clazz_id`),
    KEY `idx_cc_clazz` (`clazz_id`),
    CONSTRAINT `fk_cc_course` FOREIGN KEY (`course_id`) REFERENCES `course` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_cc_clazz` FOREIGN KEY (`clazz_id`) REFERENCES `clazz` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '课程授课班级关系表';

-- 作业表
CREATE TABLE `assignment` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '作业编号',
    `course_id`    BIGINT       NOT NULL COMMENT '所属课程',
    `teacher_id`   BIGINT       NOT NULL COMMENT '发布教师',
    `title`        VARCHAR(100) NOT NULL COMMENT '作业标题',
    `content`      TEXT         NOT NULL COMMENT '作业要求',
    `type`         VARCHAR(20)  NOT NULL DEFAULT 'HOMEWORK' COMMENT '类型：HOMEWORK/EXPERIMENT/PROGRAM',
    `full_score`   INT          NOT NULL DEFAULT 100 COMMENT '满分',
    `status`       VARCHAR(20)  NOT NULL DEFAULT 'DRAFT' COMMENT '状态：DRAFT/PUBLISHED/CLOSED',
    `allow_late`   TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否允许迟交',
    `publish_time` DATETIME     DEFAULT NULL COMMENT '发布时间',
    `deadline`     DATETIME     NOT NULL COMMENT '截止时间',
    `attachment`   VARCHAR(200) DEFAULT NULL COMMENT '附件名称',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_assignment_course` (`course_id`),
    KEY `idx_assignment_teacher` (`teacher_id`),
    CONSTRAINT `fk_assignment_course` FOREIGN KEY (`course_id`) REFERENCES `course` (`id`),
    CONSTRAINT `fk_assignment_teacher` FOREIGN KEY (`teacher_id`) REFERENCES `sys_user` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '作业发布表';

-- 作业提交表
CREATE TABLE `submission` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '提交编号',
    `assignment_id` BIGINT       NOT NULL COMMENT '作业编号',
    `student_id`    BIGINT       NOT NULL COMMENT '学生编号',
    `content`       TEXT         COMMENT '作业内容',
    `file_name`     VARCHAR(200) DEFAULT NULL COMMENT '附件原始名称',
    `file_url`      VARCHAR(300) DEFAULT NULL COMMENT '附件访问地址',
    `status`        VARCHAR(20)  NOT NULL DEFAULT 'SUBMITTED' COMMENT '状态：SUBMITTED/LATE/GRADED',
    `submit_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    `score`         INT          DEFAULT NULL COMMENT '得分',
    `comment`       TEXT         COMMENT '教师评语',
    `grader_id`     BIGINT       DEFAULT NULL COMMENT '批阅教师',
    `grade_time`    DATETIME     DEFAULT NULL COMMENT '批阅时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_submission` (`assignment_id`, `student_id`),
    KEY `idx_submission_student` (`student_id`),
    CONSTRAINT `fk_submission_assignment` FOREIGN KEY (`assignment_id`) REFERENCES `assignment` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_submission_student` FOREIGN KEY (`student_id`) REFERENCES `sys_user` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '作业提交与批阅表';

-- 通知公告表
CREATE TABLE `announcement` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '通知编号',
    `course_id`    BIGINT       DEFAULT NULL COMMENT '关联课程，全校通知为空',
    `publisher_id` BIGINT       NOT NULL COMMENT '发布人',
    `title`        VARCHAR(120) NOT NULL COMMENT '标题',
    `content`      TEXT         NOT NULL COMMENT '内容',
    `scope`        VARCHAR(20)  NOT NULL DEFAULT 'ALL' COMMENT '范围：ALL 全校 / COURSE 课程',
    `is_top`       TINYINT      NOT NULL DEFAULT 0 COMMENT '是否置顶',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    PRIMARY KEY (`id`),
    KEY `idx_announcement_course` (`course_id`),
    CONSTRAINT `fk_announcement_course` FOREIGN KEY (`course_id`) REFERENCES `course` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_announcement_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `sys_user` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '通知公告表';
