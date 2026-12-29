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
@Table(name = "course")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(nullable = false)
    private Double credit;

    @Column(nullable = false)
    private Integer hours;

    @Column(nullable = false, length = 30)
    private String semester;

    @Column(name = "teacher_id", nullable = false)
    private Long teacherId;

    @Column(name = "major_id")
    private Long majorId;

    @Column(length = 500)
    private String intro;

    @Column(nullable = false)
    private Integer status = 1;

    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime = LocalDateTime.now();
}
