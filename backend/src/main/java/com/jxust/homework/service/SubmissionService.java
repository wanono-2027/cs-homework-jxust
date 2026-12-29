package com.jxust.homework.service;

import com.jxust.homework.common.BizException;
import com.jxust.homework.common.UserContext;
import com.jxust.homework.dto.Dtos.GradeForm;
import com.jxust.homework.dto.Dtos.SubmissionForm;
import com.jxust.homework.dto.Dtos.SubmissionView;
import com.jxust.homework.entity.Assignment;
import com.jxust.homework.entity.Clazz;
import com.jxust.homework.entity.Course;
import com.jxust.homework.entity.Role;
import com.jxust.homework.entity.Submission;
import com.jxust.homework.entity.User;
import com.jxust.homework.repository.AssignmentRepository;
import com.jxust.homework.repository.ClazzRepository;
import com.jxust.homework.repository.SubmissionRepository;
import com.jxust.homework.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final ClazzRepository clazzRepository;
    private final CourseService courseService;
    private final AssignmentService assignmentService;

    public SubmissionService(SubmissionRepository submissionRepository, AssignmentRepository assignmentRepository,
                             UserRepository userRepository, ClazzRepository clazzRepository,
                             CourseService courseService, AssignmentService assignmentService) {
        this.submissionRepository = submissionRepository;
        this.assignmentRepository = assignmentRepository;
        this.userRepository = userRepository;
        this.clazzRepository = clazzRepository;
        this.courseService = courseService;
        this.assignmentService = assignmentService;
    }

    @Transactional
    public SubmissionView submit(SubmissionForm form) {
        User student = userRepository.findById(UserContext.id())
                .orElseThrow(() -> new BizException("用户不存在"));
        if (student.getRole() != Role.STUDENT) {
            throw new BizException(403, "只有学生可以提交作业");
        }
        Assignment assignment = assignmentService.requireAssignment(form.assignmentId());
        if (!"PUBLISHED".equals(assignment.getStatus())) {
            throw new BizException("作业未发布或已关闭，无法提交");
        }
        Course course = courseService.requireCourse(assignment.getCourseId());
        if (student.getClazzId() == null
                || courseService.studentsOfCourse(course.getId()).stream()
                .noneMatch(s -> s.getId().equals(student.getId()))) {
            throw new BizException(403, "你未选修该课程");
        }
        LocalDateTime now = LocalDateTime.now();
        boolean late = now.isAfter(assignment.getDeadline());
        if (late && !Boolean.TRUE.equals(assignment.getAllowLate())) {
            throw new BizException("已超过截止时间，且该作业不允许迟交");
        }
        Submission submission = submissionRepository
                .findByAssignmentIdAndStudentId(assignment.getId(), student.getId())
                .orElseGet(Submission::new);
        if (submission.getId() != null && "GRADED".equals(submission.getStatus())) {
            throw new BizException("作业已批阅，如需修改请联系任课教师");
        }
        submission.setAssignmentId(assignment.getId());
        submission.setStudentId(student.getId());
        submission.setContent(form.content());
        submission.setFileName(form.fileName());
        submission.setFileUrl(form.fileUrl());
        submission.setSubmitTime(now);
        submission.setStatus(late ? "LATE" : "SUBMITTED");
        Submission saved = submissionRepository.save(submission);
        return assignmentService.submissionView(saved, assignment, course, clazzNameOf(student));
    }

    public List<SubmissionView> listByAssignment(Long assignmentId) {
        Assignment assignment = assignmentService.requireAssignment(assignmentId);
        assignmentService.requireManageAssignment(assignment);
        Course course = courseService.requireCourse(assignment.getCourseId());
        List<SubmissionView> views = new ArrayList<>();
        for (Submission submission : submissionRepository.findByAssignmentIdOrderBySubmitTimeAsc(assignmentId)) {
            User student = userRepository.findById(submission.getStudentId()).orElse(null);
            views.add(assignmentService.submissionView(submission, assignment, course, clazzNameOf(student)));
        }
        return views;
    }

    public List<SubmissionView> pendingForTeacher() {
        Long teacherId = UserContext.id();
        List<SubmissionView> result = new ArrayList<>();
        for (Assignment assignment : assignmentRepository.findByTeacherIdOrderByCreateTimeDesc(teacherId)) {
            Course course = courseService.requireCourse(assignment.getCourseId());
            for (Submission submission : submissionRepository.findByAssignmentId(assignment.getId())) {
                if ("GRADED".equals(submission.getStatus())) {
                    continue;
                }
                User student = userRepository.findById(submission.getStudentId()).orElse(null);
                result.add(assignmentService.submissionView(submission, assignment, course, clazzNameOf(student)));
            }
        }
        return result;
    }

    @Transactional
    public SubmissionView grade(Long submissionId, GradeForm form) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new BizException("提交记录不存在"));
        Assignment assignment = assignmentService.requireAssignment(submission.getAssignmentId());
        assignmentService.requireManageAssignment(assignment);
        if (form.score() < 0 || form.score() > assignment.getFullScore()) {
            throw new BizException("分数必须在 0 ~ " + assignment.getFullScore() + " 之间");
        }
        submission.setScore(form.score());
        submission.setComment(form.comment());
        submission.setStatus("GRADED");
        submission.setGraderId(UserContext.id());
        submission.setGradeTime(LocalDateTime.now());
        Submission saved = submissionRepository.save(submission);
        Course course = courseService.requireCourse(assignment.getCourseId());
        User student = userRepository.findById(submission.getStudentId()).orElse(null);
        return assignmentService.submissionView(saved, assignment, course, clazzNameOf(student));
    }

    public List<SubmissionView> mySubmissions() {
        List<SubmissionView> result = new ArrayList<>();
        for (Submission submission : submissionRepository.findByStudentIdOrderBySubmitTimeDesc(UserContext.id())) {
            Assignment assignment = assignmentService.requireAssignment(submission.getAssignmentId());
            Course course = courseService.requireCourse(assignment.getCourseId());
            User student = userRepository.findById(submission.getStudentId()).orElse(null);
            result.add(assignmentService.submissionView(submission, assignment, course, clazzNameOf(student)));
        }
        return result;
    }

    private String clazzNameOf(User user) {
        if (user == null || user.getClazzId() == null) {
            return "-";
        }
        return clazzRepository.findById(user.getClazzId()).map(Clazz::getName).orElse("-");
    }
}
