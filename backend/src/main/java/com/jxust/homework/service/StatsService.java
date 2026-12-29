package com.jxust.homework.service;

import com.jxust.homework.common.UserContext;
import com.jxust.homework.dto.Dtos.AdminDashboard;
import com.jxust.homework.dto.Dtos.AssignmentView;
import com.jxust.homework.dto.Dtos.CourseBrief;
import com.jxust.homework.dto.Dtos.CourseView;
import com.jxust.homework.dto.Dtos.NameValue;
import com.jxust.homework.dto.Dtos.RecentSubmission;
import com.jxust.homework.dto.Dtos.StudentDashboard;
import com.jxust.homework.dto.Dtos.SubmissionView;
import com.jxust.homework.dto.Dtos.TeacherDashboard;
import com.jxust.homework.entity.Assignment;
import com.jxust.homework.entity.Course;
import com.jxust.homework.entity.Major;
import com.jxust.homework.entity.Role;
import com.jxust.homework.entity.Submission;
import com.jxust.homework.entity.User;
import com.jxust.homework.repository.AssignmentRepository;
import com.jxust.homework.repository.ClazzRepository;
import com.jxust.homework.repository.CourseRepository;
import com.jxust.homework.repository.MajorRepository;
import com.jxust.homework.repository.SubmissionRepository;
import com.jxust.homework.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class StatsService {

    private final UserRepository userRepository;
    private final MajorRepository majorRepository;
    private final ClazzRepository clazzRepository;
    private final CourseRepository courseRepository;
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final CourseService courseService;
    private final AssignmentService assignmentService;

    public StatsService(UserRepository userRepository, MajorRepository majorRepository,
                        ClazzRepository clazzRepository, CourseRepository courseRepository,
                        AssignmentRepository assignmentRepository, SubmissionRepository submissionRepository,
                        CourseService courseService, AssignmentService assignmentService) {
        this.userRepository = userRepository;
        this.majorRepository = majorRepository;
        this.clazzRepository = clazzRepository;
        this.courseRepository = courseRepository;
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.courseService = courseService;
        this.assignmentService = assignmentService;
    }

    public AdminDashboard adminDashboard() {
        long studentCount = userRepository.countByRole(Role.STUDENT);
        long teacherCount = userRepository.countByRole(Role.TEACHER);
        List<Major> majors = majorRepository.findAllByOrderByCodeAsc();
        List<Course> courses = courseRepository.findAll();
        List<Assignment> assignments = assignmentRepository.findAll();
        List<Submission> submissions = submissionRepository.findAll();

        List<Assignment> published = assignments.stream()
                .filter(a -> !"DRAFT".equals(a.getStatus())).toList();
        long expected = published.stream()
                .mapToLong(a -> courseService.studentIdsOfCourse(a.getCourseId()).size())
                .sum();
        double rate = expected == 0 ? 0 : Math.min(100, submissions.size() * 100.0 / expected);

        List<NameValue> majorDistribution = majors.stream()
                .map(major -> new NameValue(major.getName(), studentsOfMajor(major.getId())))
                .toList();

        return new AdminDashboard(studentCount, teacherCount, majors.size(), clazzRepository.count(),
                courses.size(), assignments.size(), submissions.size(), round(rate), majorDistribution,
                scoreDistribution(submissions, 100), recentSubmissions(submissions, 6));
    }

    private long studentsOfMajor(Long majorId) {
        return clazzRepository.findByMajorIdOrderByCodeAsc(majorId).stream()
                .mapToLong(clazz -> userRepository.countByClazzId(clazz.getId()))
                .sum();
    }

    public TeacherDashboard teacherDashboard() {
        Long teacherId = UserContext.id();
        List<Course> courses = courseRepository.findByTeacherIdOrderByIdDesc(teacherId);
        List<Assignment> assignments = assignmentRepository.findByTeacherIdOrderByCreateTimeDesc(teacherId);
        List<Long> assignmentIds = assignments.stream().map(Assignment::getId).toList();
        List<Submission> submissions = assignmentIds.isEmpty() ? List.of()
                : assignmentIds.stream()
                .flatMap(id -> submissionRepository.findByAssignmentId(id).stream())
                .toList();
        long pending = submissions.stream().filter(s -> !"GRADED".equals(s.getStatus())).count();
        List<Submission> graded = submissions.stream().filter(s -> s.getScore() != null).toList();
        double avg = graded.isEmpty() ? 0 : graded.stream().mapToInt(Submission::getScore).average().orElse(0);

        List<CourseBrief> briefs = new ArrayList<>();
        for (Course course : courses) {
            List<Assignment> courseAssignments = assignments.stream()
                    .filter(a -> a.getCourseId().equals(course.getId())).toList();
            List<Long> courseAssignmentIds = courseAssignments.stream().map(Assignment::getId).toList();
            List<Submission> courseSubmissions = courseAssignmentIds.isEmpty() ? List.of()
                    : courseAssignmentIds.stream()
                    .flatMap(id -> submissionRepository.findByAssignmentId(id).stream()).toList();
            long coursePending = courseSubmissions.stream()
                    .filter(s -> !"GRADED".equals(s.getStatus())).count();
            double courseAvg = courseSubmissions.stream().filter(s -> s.getScore() != null)
                    .mapToInt(Submission::getScore).average().orElse(0);
            briefs.add(new CourseBrief(course.getId(), course.getName(), course.getCode(),
                    courseService.studentIdsOfCourse(course.getId()).size(), courseAssignments.size(),
                    coursePending, round(courseAvg)));
        }

        return new TeacherDashboard(courses.size(), assignments.size(), submissions.size(), pending,
                round(avg), briefs, scoreDistribution(submissions, 100), recentSubmissions(submissions, 6));
    }

    public StudentDashboard studentDashboard() {
        Long studentId = UserContext.id();
        List<CourseView> courses = courseService.myCourses();
        List<AssignmentView> assignments = assignmentService.mine();
        List<AssignmentView> pendingAssignments = assignments.stream()
                .filter(a -> a.mySubmission() == null && "PUBLISHED".equals(a.status()))
                .sorted(Comparator.comparing(AssignmentView::deadline))
                .toList();
        List<SubmissionView> mySubmissions = new ArrayList<>();
        for (Submission submission : submissionRepository.findByStudentIdOrderBySubmitTimeDesc(studentId)) {
            Assignment assignment = assignmentService.requireAssignment(submission.getAssignmentId());
            Course course = courseService.requireCourse(assignment.getCourseId());
            mySubmissions.add(assignmentService.submissionView(submission, assignment, course, null));
        }
        List<SubmissionView> graded = mySubmissions.stream().filter(s -> s.score() != null).toList();
        double avg = graded.isEmpty() ? 0 : graded.stream().mapToInt(SubmissionView::score).average().orElse(0);
        List<NameValue> trend = graded.stream()
                .filter(s -> s.gradeTime() != null)
                .sorted(Comparator.comparing(SubmissionView::gradeTime))
                .map(s -> new NameValue(s.assignmentTitle(), s.score()))
                .toList();

        return new StudentDashboard(courses.size(), pendingAssignments.size(), mySubmissions.size(),
                graded.size(), round(avg), trend, pendingAssignments.stream().limit(5).toList());
    }

    private List<NameValue> scoreDistribution(List<Submission> submissions, int fullScore) {
        int[] buckets = new int[5];
        for (Submission submission : submissions) {
            if (submission.getScore() == null) {
                continue;
            }
            double ratio = submission.getScore() * 1.0 / fullScore;
            if (ratio < 0.6) {
                buckets[0]++;
            } else if (ratio < 0.7) {
                buckets[1]++;
            } else if (ratio < 0.8) {
                buckets[2]++;
            } else if (ratio < 0.9) {
                buckets[3]++;
            } else {
                buckets[4]++;
            }
        }
        String[] labels = {"不及格(<60)", "及格(60-69)", "中等(70-79)", "良好(80-89)", "优秀(90-100)"};
        List<NameValue> result = new ArrayList<>();
        for (int i = 0; i < labels.length; i++) {
            result.add(new NameValue(labels[i], buckets[i]));
        }
        return result;
    }

    private List<RecentSubmission> recentSubmissions(List<Submission> submissions, int limit) {
        return submissions.stream()
                .sorted(Comparator.comparing(Submission::getSubmitTime).reversed())
                .limit(limit)
                .map(submission -> {
                    Assignment assignment = assignmentRepository.findById(submission.getAssignmentId()).orElse(null);
                    Course course = assignment == null ? null
                            : courseRepository.findById(assignment.getCourseId()).orElse(null);
                    User student = userRepository.findById(submission.getStudentId()).orElse(null);
                    return new RecentSubmission(student == null ? "-" : student.getRealName(),
                            assignment == null ? "-" : assignment.getTitle(),
                            course == null ? "-" : course.getName(),
                            submission.getSubmitTime(), statusLabel(submission.getStatus()));
                })
                .toList();
    }

    private String statusLabel(String status) {
        return switch (status) {
            case "GRADED" -> "已批阅";
            case "LATE" -> "迟交";
            default -> "已提交";
        };
    }

    private double round(double value) {
        return Math.round(value * 10) / 10.0;
    }
}
