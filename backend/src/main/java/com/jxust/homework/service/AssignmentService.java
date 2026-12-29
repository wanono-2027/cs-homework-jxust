package com.jxust.homework.service;

import com.jxust.homework.common.BizException;
import com.jxust.homework.common.UserContext;
import com.jxust.homework.dto.Dtos.AssignmentForm;
import com.jxust.homework.dto.Dtos.AssignmentView;
import com.jxust.homework.entity.Assignment;
import com.jxust.homework.entity.Course;
import com.jxust.homework.entity.CourseClazz;
import com.jxust.homework.entity.Role;
import com.jxust.homework.entity.Submission;
import com.jxust.homework.entity.User;
import com.jxust.homework.repository.AssignmentRepository;
import com.jxust.homework.repository.CourseClazzRepository;
import com.jxust.homework.repository.SubmissionRepository;
import com.jxust.homework.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final CourseClazzRepository courseClazzRepository;
    private final UserRepository userRepository;
    private final CourseService courseService;

    public AssignmentService(AssignmentRepository assignmentRepository, SubmissionRepository submissionRepository,
                             CourseClazzRepository courseClazzRepository, UserRepository userRepository,
                             CourseService courseService) {
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.courseClazzRepository = courseClazzRepository;
        this.userRepository = userRepository;
        this.courseService = courseService;
    }

    public List<AssignmentView> listByCourse(Long courseId) {
        Course course = courseService.requireCourse(courseId);
        UserContext.CurrentUser current = UserContext.get();
        Long currentStudentId = null;
        if (current.role() == Role.STUDENT) {
            requireStudentInCourse(courseId, current.id());
            currentStudentId = current.id();
        } else if (current.role() == Role.TEACHER && !course.getTeacherId().equals(current.id())) {
            throw new BizException(403, "只能查看本人负责课程的作业");
        }
        Long studentId = currentStudentId;
        List<Assignment> assignments = assignmentRepository.findByCourseIdOrderByCreateTimeDesc(courseId);
        return assignments.stream()
                .filter(a -> current.role() != Role.STUDENT || !"DRAFT".equals(a.getStatus()))
                .map(a -> toView(a, studentId))
                .toList();
    }

    public List<AssignmentView> mine() {
        UserContext.CurrentUser current = UserContext.get();
        if (current.role() == Role.TEACHER) {
            return assignmentRepository.findByTeacherIdOrderByCreateTimeDesc(current.id()).stream()
                    .map(a -> toView(a, null)).toList();
        }
        if (current.role() == Role.STUDENT) {
            User student = userRepository.findById(current.id()).orElseThrow(() -> new BizException("用户不存在"));
            if (student.getClazzId() == null) {
                return List.of();
            }
            List<Long> courseIds = courseClazzRepository.findByClazzId(student.getClazzId()).stream()
                    .map(CourseClazz::getCourseId).distinct().toList();
            if (courseIds.isEmpty()) {
                return List.of();
            }
            return assignmentRepository.findByCourseIdInOrderByDeadlineDesc(courseIds).stream()
                    .filter(a -> !"DRAFT".equals(a.getStatus()))
                    .map(a -> toView(a, current.id())).toList();
        }
        return assignmentRepository.findAll().stream().map(a -> toView(a, null)).toList();
    }

    public AssignmentView detail(Long id) {
        Assignment assignment = requireAssignment(id);
        UserContext.CurrentUser current = UserContext.get();
        Long studentId = null;
        if (current.role() == Role.STUDENT) {
            requireStudentInCourse(assignment.getCourseId(), current.id());
            if ("DRAFT".equals(assignment.getStatus())) {
                throw new BizException(403, "作业尚未发布");
            }
            studentId = current.id();
        }
        return toView(assignment, studentId);
    }

    @Transactional
    public AssignmentView create(AssignmentForm form) {
        Course course = courseService.requireManageable(form.courseId());
        Assignment assignment = new Assignment();
        applyForm(assignment, form);
        assignment.setCourseId(course.getId());
        assignment.setTeacherId(course.getTeacherId());
        assignment.setStatus("DRAFT");
        return toView(assignmentRepository.save(assignment), null);
    }

    @Transactional
    public AssignmentView update(Long id, AssignmentForm form) {
        Assignment assignment = requireAssignment(id);
        requireManageAssignment(assignment);
        if (!assignment.getCourseId().equals(form.courseId())) {
            Course course = courseService.requireManageable(form.courseId());
            assignment.setCourseId(course.getId());
            assignment.setTeacherId(course.getTeacherId());
        }
        applyForm(assignment, form);
        return toView(assignmentRepository.save(assignment), null);
    }

    private void applyForm(Assignment assignment, AssignmentForm form) {
        assignment.setTitle(form.title().trim());
        assignment.setContent(form.content());
        assignment.setType(form.type() == null || form.type().isBlank() ? "HOMEWORK" : form.type());
        assignment.setFullScore(form.fullScore());
        assignment.setAllowLate(form.allowLate() == null || form.allowLate());
        assignment.setDeadline(form.deadline());
    }

    @Transactional
    public AssignmentView publish(Long id) {
        Assignment assignment = requireAssignment(id);
        requireManageAssignment(assignment);
        if (assignment.getPublishTime() == null) {
            assignment.setPublishTime(LocalDateTime.now());
        }
        assignment.setStatus("PUBLISHED");
        return toView(assignmentRepository.save(assignment), null);
    }

    @Transactional
    public AssignmentView close(Long id) {
        Assignment assignment = requireAssignment(id);
        requireManageAssignment(assignment);
        assignment.setStatus("CLOSED");
        return toView(assignmentRepository.save(assignment), null);
    }

    @Transactional
    public void delete(Long id) {
        Assignment assignment = requireAssignment(id);
        requireManageAssignment(assignment);
        submissionRepository.deleteByAssignmentId(id);
        assignmentRepository.delete(assignment);
    }

    public Assignment requireAssignment(Long id) {
        return assignmentRepository.findById(id).orElseThrow(() -> new BizException("作业不存在"));
    }

    public void requireManageAssignment(Assignment assignment) {
        UserContext.CurrentUser current = UserContext.get();
        if (current.role() == Role.ADMIN) {
            return;
        }
        if (current.role() != Role.TEACHER || !assignment.getTeacherId().equals(current.id())) {
            throw new BizException(403, "只能管理本人发布的作业");
        }
    }

    private void requireStudentInCourse(Long courseId, Long studentId) {
        User student = userRepository.findById(studentId).orElseThrow(() -> new BizException("用户不存在"));
        boolean enrolled = student.getClazzId() != null && courseClazzRepository.findByCourseId(courseId).stream()
                .anyMatch(relation -> relation.getClazzId().equals(student.getClazzId()));
        if (!enrolled) {
            throw new BizException(403, "你未选修该课程");
        }
    }

    public AssignmentView toView(Assignment assignment, Long studentId) {
        Course course = courseService.requireCourse(assignment.getCourseId());
        User teacher = userRepository.findById(assignment.getTeacherId()).orElse(null);
        String teacherName = teacher == null ? "未分配" : teacher.getRealName();
        long studentCount = courseService.studentIdsOfCourse(course.getId()).size();
        List<Submission> submissions = submissionRepository.findByAssignmentId(assignment.getId());
        long graded = submissions.stream().filter(s -> "GRADED".equals(s.getStatus())).count();
        Submission mySubmission = studentId == null ? null
                : submissions.stream().filter(s -> s.getStudentId().equals(studentId)).findFirst().orElse(null);
        return new AssignmentView(assignment.getId(), course.getId(), course.getName(), teacherName,
                assignment.getTitle(), assignment.getContent(), assignment.getType(), assignment.getFullScore(),
                assignment.getStatus(), assignment.getAllowLate(), assignment.getDeadline(),
                assignment.getPublishTime(), assignment.getCreateTime(),
                studentCount, submissions.size(), graded,
                mySubmission == null ? null : submissionView(mySubmission, assignment, course, null));
    }

    public com.jxust.homework.dto.Dtos.SubmissionView submissionView(Submission submission, Assignment assignment,
                                                                     Course course, String clazzName) {
        User student = userRepository.findById(submission.getStudentId()).orElse(null);
        return new com.jxust.homework.dto.Dtos.SubmissionView(
                submission.getId(), assignment.getId(), assignment.getTitle(), course.getId(), course.getName(),
                submission.getStudentId(),
                student == null ? "未知学生" : student.getRealName(),
                student == null ? "-" : student.getUserNo(),
                clazzName, submission.getContent(), submission.getFileName(), submission.getFileUrl(),
                submission.getStatus(), submission.getSubmitTime(), submission.getScore(), submission.getComment(),
                submission.getGradeTime(), assignment.getFullScore(), assignment.getDeadline());
    }
}
