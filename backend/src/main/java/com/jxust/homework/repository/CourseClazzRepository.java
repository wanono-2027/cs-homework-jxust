package com.jxust.homework.repository;

import com.jxust.homework.entity.CourseClazz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface CourseClazzRepository extends JpaRepository<CourseClazz, Long> {

    List<CourseClazz> findByCourseId(Long courseId);

    List<CourseClazz> findByClazzId(Long clazzId);

    List<CourseClazz> findByCourseIdIn(List<Long> courseIds);

    @Transactional
    void deleteByCourseId(Long courseId);
}
