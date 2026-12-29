package com.jxust.homework.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "assignment")
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(name = "teacher_id", nullable = false)
    private Long teacherId;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    /** HOMEWORK 平时作业 / EXPERIMENT 实验报告 / PROGRAM 编程题 */
    @Column(nullable = false, length = 20)
    private String type = "HOMEWORK";

    @Column(name = "full_score", nullable = false)
    private Integer fullScore = 100;

    @Column(nullable = false, length = 20)
    private String status = "DRAFT";

    @Column(nullable = false)
    private Boolean allowLate = Boolean.TRUE;

    @Column(name = "publish_time")
    private LocalDateTime publishTime;

    @Column(nullable = false)
    private LocalDateTime deadline;

    @Column(length = 200)
    private String attachment;

    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime = LocalDateTime.now();
}
