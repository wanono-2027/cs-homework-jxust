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
@Table(name = "submission")
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "assignment_id", nullable = false)
    private Long assignmentId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "file_name", length = 200)
    private String fileName;

    @Column(name = "file_url", length = 300)
    private String fileUrl;

    /** SUBMITTED 已提交 / LATE 迟交 / GRADED 已批阅 */
    @Column(nullable = false, length = 20)
    private String status = "SUBMITTED";

    @Column(name = "submit_time", nullable = false)
    private LocalDateTime submitTime = LocalDateTime.now();

    private Integer score;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @Column(name = "grader_id")
    private Long graderId;

    @Column(name = "grade_time")
    private LocalDateTime gradeTime;
}
