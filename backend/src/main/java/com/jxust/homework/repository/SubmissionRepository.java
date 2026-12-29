package com.jxust.homework.repository;

import com.jxust.homework.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    List<Submission> findByAssignmentIdOrderBySubmitTimeAsc(Long assignmentId);

    List<Submission> findByAssignmentId(Long assignmentId);

    Optional<Submission> findByAssignmentIdAndStudentId(Long assignmentId, Long studentId);

    List<Submission> findByStudentIdOrderBySubmitTimeDesc(Long studentId);

    List<Submission> findByStudentIdInAndAssignmentId(List<Long> studentIds, Long assignmentId);

    long countByAssignmentIdAndStatus(Long assignmentId, String status);

    long countByStudentIdAndStatus(Long studentId, String status);

    long countByStatus(String status);

    @Modifying
    @Transactional
    void deleteByAssignmentId(Long assignmentId);
}
