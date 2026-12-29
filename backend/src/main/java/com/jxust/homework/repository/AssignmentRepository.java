package com.jxust.homework.repository;

import com.jxust.homework.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findByCourseIdOrderByCreateTimeDesc(Long courseId);

    List<Assignment> findByCourseIdInOrderByDeadlineDesc(List<Long> courseIds);

    List<Assignment> findByTeacherIdOrderByCreateTimeDesc(Long teacherId);

    long countByCourseId(Long courseId);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.transaction.annotation.Transactional
    void deleteByCourseId(Long courseId);
}
