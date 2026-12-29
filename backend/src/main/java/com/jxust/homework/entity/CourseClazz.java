package com.jxust.homework.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * 教学班与行政班级的对应关系：一门课程可以面向多个班级授课。
 */
@Getter
@Setter
@Entity
@Table(name = "course_clazz")
public class CourseClazz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(name = "clazz_id", nullable = false)
    private Long clazzId;
}
