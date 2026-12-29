package com.jxust.homework.dto;

import com.jxust.homework.entity.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统内的请求体与视图对象。使用 record 精简定义，避免大量样板代码。
 */
public final class Dtos {

    private Dtos() {
    }

    /* ---------- 认证与个人中心 ---------- */

    public record LoginRequest(
            @NotBlank(message = "用户名不能为空") String username,
            @NotBlank(message = "密码不能为空") String password) {
    }

    public record RegisterRequest(
            @NotBlank(message = "用户名不能为空") @Size(min = 3, max = 20, message = "用户名长度需为 3-20 位") String username,
            @NotBlank(message = "密码不能为空") @Size(min = 6, max = 30, message = "密码长度需为 6-30 位") String password,
            @NotBlank(message = "姓名不能为空") String realName,
            @NotBlank(message = "学号不能为空") String userNo,
            @NotNull(message = "请选择班级") Long clazzId,
            String email,
            String phone) {
    }

    public record LoginResponse(String token, UserView user) {
    }

    public record ChangePasswordRequest(
            @NotBlank(message = "原密码不能为空") String oldPassword,
            @NotBlank(message = "新密码不能为空") @Size(min = 6, max = 30, message = "新密码长度需为 6-30 位") String newPassword) {
    }

    public record ProfileForm(
            @NotBlank(message = "姓名不能为空") String realName,
            String email,
            String phone) {
    }

    /* ---------- 用户管理 ---------- */

    public record UserForm(
            @NotBlank(message = "用户名不能为空") String username,
            String password,
            @NotBlank(message = "姓名不能为空") String realName,
            @NotNull(message = "请选择角色") Role role,
            String userNo,
            String email,
            String phone,
            Long clazzId,
            Integer status) {
    }

    public record UserView(Long id, String username, String realName, Role role, String roleLabel,
                           String userNo, String email, String phone, Long clazzId, String clazzName,
                           String majorName, Integer status, LocalDateTime createTime) {
    }

    /* ---------- 专业与班级 ---------- */

    public record MajorForm(
            @NotBlank(message = "专业代码不能为空") String code,
            @NotBlank(message = "专业名称不能为空") String name,
            @NotBlank(message = "所属学院不能为空") String college,
            String description) {
    }

    public record MajorView(Long id, String code, String name, String college, String description,
                            long clazzCount, long studentCount, LocalDateTime createTime) {
    }

    public record ClazzForm(
            @NotBlank(message = "班级编号不能为空") String code,
            @NotBlank(message = "班级名称不能为空") String name,
            @NotNull(message = "请选择所属专业") Long majorId,
            @NotBlank(message = "年级不能为空") String grade,
            String counselor) {
    }

    public record ClazzView(Long id, String code, String name, Long majorId, String majorName,
                            String grade, String counselor, long studentCount) {
    }

    /* ---------- 课程 ---------- */

    public record CourseForm(
            @NotBlank(message = "课程代码不能为空") String code,
            @NotBlank(message = "课程名称不能为空") String name,
            @NotNull(message = "学分不能为空") Double credit,
            @NotNull(message = "学时不能为空") Integer hours,
            @NotBlank(message = "学期不能为空") String semester,
            @NotNull(message = "请选择任课教师") Long teacherId,
            Long majorId,
            String intro,
            Integer status,
            List<Long> clazzIds) {
    }

    public record CourseView(Long id, String code, String name, Double credit, Integer hours, String semester,
                             Long teacherId, String teacherName, Long majorId, String majorName, String intro,
                             Integer status, List<Long> clazzIds, List<String> clazzNames,
                             long studentCount, long assignmentCount, LocalDateTime createTime) {
    }

    /* ---------- 作业 ---------- */

    public record AssignmentForm(
            @NotNull(message = "请选择课程") Long courseId,
            @NotBlank(message = "作业标题不能为空") String title,
            @NotBlank(message = "作业要求不能为空") String content,
            String type,
            @NotNull(message = "满分不能为空") Integer fullScore,
            Boolean allowLate,
            @NotNull(message = "请设置截止时间") LocalDateTime deadline) {
    }

    public record AssignmentView(Long id, Long courseId, String courseName, String teacherName, String title,
                                 String content, String type, Integer fullScore, String status, Boolean allowLate,
                                 LocalDateTime deadline, LocalDateTime publishTime, LocalDateTime createTime,
                                 long studentCount, long submitCount, long gradedCount, SubmissionView mySubmission) {
    }

    /* ---------- 提交与批阅 ---------- */

    public record SubmissionForm(
            @NotNull(message = "作业编号不能为空") Long assignmentId,
            @NotBlank(message = "请填写作业内容") String content,
            String fileName,
            String fileUrl) {
    }

    public record GradeForm(
            @NotNull(message = "请填写分数") Integer score,
            String comment) {
    }

    public record SubmissionView(Long id, Long assignmentId, String assignmentTitle, Long courseId, String courseName,
                                 Long studentId, String studentName, String studentNo, String clazzName,
                                 String content, String fileName, String fileUrl, String status,
                                 LocalDateTime submitTime, Integer score, String comment, LocalDateTime gradeTime,
                                 Integer fullScore, LocalDateTime deadline) {
    }

    /* ---------- 通知公告 ---------- */

    public record AnnouncementForm(
            Long courseId,
            @NotBlank(message = "标题不能为空") String title,
            @NotBlank(message = "内容不能为空") String content,
            String scope,
            Integer top) {
    }

    public record AnnouncementView(Long id, Long courseId, String courseName, String title, String content,
                                   String scope, Integer top, String publisherName, String publisherRole,
                                   LocalDateTime createTime) {
    }

    /* ---------- 统计看板 ---------- */

    public record NameValue(String name, double value) {
    }

    public record RecentSubmission(String studentName, String assignmentTitle, String courseName,
                                   LocalDateTime submitTime, String status) {
    }

    public record AdminDashboard(long studentCount, long teacherCount, long majorCount, long clazzCount,
                                 long courseCount, long assignmentCount, long submissionCount,
                                 double submissionRate, List<NameValue> majorDistribution,
                                 List<NameValue> scoreDistribution, List<RecentSubmission> recentSubmissions) {
    }

    public record CourseBrief(Long id, String name, String code, long studentCount, long assignmentCount,
                              long pendingGrade, double avgScore) {
    }

    public record TeacherDashboard(long courseCount, long assignmentCount, long submissionCount, long pendingGrade,
                                   double avgScore, List<CourseBrief> courses,
                                   List<NameValue> scoreDistribution, List<RecentSubmission> recentSubmissions) {
    }

    public record StudentDashboard(long courseCount, long pendingAssignment, long submittedCount, long gradedCount,
                                   double avgScore, List<NameValue> scoreTrend,
                                   List<AssignmentView> upcomingAssignments) {
    }
}
