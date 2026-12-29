package com.jxust.homework.service;

import com.jxust.homework.common.BizException;
import com.jxust.homework.common.UserContext;
import com.jxust.homework.dto.Dtos.CourseForm;
import com.jxust.homework.dto.Dtos.CourseView;
import com.jxust.homework.dto.Dtos.UserView;
import com.jxust.homework.entity.Clazz;
import com.jxust.homework.entity.Course;
import com.jxust.homework.entity.CourseClazz;
import com.jxust.homework.entity.Major;
import com.jxust.homework.entity.Role;
import com.jxust.homework.entity.User;
import com.jxust.homework.repository.AssignmentRepository;
import com.jxust.homework.repository.ClazzRepository;
import com.jxust.homework.repository.CourseClazzRepository;
import com.jxust.homework.repository.CourseRepository;
import com.jxust.homework.repository.MajorRepository;
import com.jxust.homework.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final CourseClazzRepository courseClazzRepository;
    private final ClazzRepository clazzRepository;
    private final MajorRepository majorRepository;
    private final UserRepository userRepository;
    private final AssignmentRepository assignmentRepository;
    private final AuthService authService;

    public CourseService(CourseRepository courseRepository, CourseClazzRepository courseClazzRepository,
                         ClazzRepository clazzRepository, MajorRepository majorRepository,
                         UserRepository userRepository, AssignmentRepository assignmentRepository,
                         AuthService authService) {
        this.courseRepository = courseRepository;
        this.courseClazzRepository = courseClazzRepository;
        this.clazzRepository = clazzRepository;
        this.majorRepository = majorRepository;
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
        this.authService = authService;
    }

    public List<CourseView> list(String keyword, String semester, Long teacherId) {
        List<Course> courses = courseRepository.search(
                keyword == null ? "" : keyword.trim(),
                semester == null ? "" : semester.trim(),
                teacherId);
        return courses.stream().map(this::toView).toList();
    }

    public List<CourseView> myCourses() {
        UserContext.CurrentUser current = UserContext.get();
        if (current.role() == Role.TEACHER) {
            return courseRepository.findByTeacherIdOrderByIdDesc(current.id()).stream().map(this::toView).toList();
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
            return courseRepository.findByIdInOrderByIdDesc(courseIds).stream().map(this::toView).toList();
        }
        return list(null, null, null);
    }

    public CourseView detail(Long id) {
        return toView(requireCourse(id));
    }

    public Course requireCourse(Long id) {
        return courseRepository.findById(id).orElseThrow(() -> new BizException("课程不存在"));
    }

    /**
     * 校验课程归属：管理员可操作全部课程，教师只能操作自己的课程。
     */
    public Course requireManageable(Long courseId) {
        Course course = requireCourse(courseId);
        UserContext.CurrentUser current = UserContext.get();
        if (current.role() == Role.TEACHER && !course.getTeacherId().equals(current.id())) {
            throw new BizException(403, "只能操作本人负责的课程");
        }
        return course;
    }

    @Transactional
    public CourseView create(CourseForm form) {
        if (courseRepository.existsByCode(form.code().trim())) {
            throw new BizException("课程代码已存在");
        }
        Course course = new Course();
        applyForm(course, form);
        Course saved = courseRepository.save(course);
        saveClazzes(saved.getId(), form.clazzIds());
        return toView(saved);
    }

    @Transactional
    public CourseView update(Long id, CourseForm form) {
        Course course = courseRepository.findById(id).orElseThrow(() -> new BizException("课程不存在"));
        if (!course.getCode().equals(form.code().trim()) && courseRepository.existsByCode(form.code().trim())) {
            throw new BizException("课程代码已存在");
        }
        UserContext.CurrentUser current = UserContext.get();
        if (current.role() == Role.TEACHER && !course.getTeacherId().equals(current.id())) {
            throw new BizException(403, "只能修改本人负责的课程");
        }
        applyForm(course, form);
        Course saved = courseRepository.save(course);
        replaceClazzes(saved.getId(), form.clazzIds());
        return toView(saved);
    }

    private void applyForm(Course course, CourseForm form) {
        User teacher = userRepository.findById(form.teacherId())
                .orElseThrow(() -> new BizException("任课教师不存在"));
        if (teacher.getRole() != Role.TEACHER) {
            throw new BizException("所选任课教师角色不正确");
        }
        course.setCode(form.code().trim());
        course.setName(form.name().trim());
        course.setCredit(form.credit());
        course.setHours(form.hours());
        course.setSemester(form.semester().trim());
        course.setTeacherId(form.teacherId());
        course.setMajorId(form.majorId());
        course.setIntro(form.intro());
        course.setStatus(form.status() == null ? 1 : form.status());
    }

    private void saveClazzes(Long courseId, List<Long> clazzIds) {
        if (clazzIds == null) {
            return;
        }
        for (Long clazzId : validateClazzIds(clazzIds)) {
            CourseClazz relation = new CourseClazz();
            relation.setCourseId(courseId);
            relation.setClazzId(clazzId);
            courseClazzRepository.save(relation);
        }
    }

    /**
     * 更新授课班级：只删除已移除的关系、新增缺少的关系。
     * 直接“先删后插”会因 Hibernate 先执行 insert 后执行 delete 而触发唯一键冲突。
     */
    private void replaceClazzes(Long courseId, List<Long> clazzIds) {
        if (clazzIds == null) {
            return;
        }
        Set<Long> target = validateClazzIds(clazzIds);
        List<CourseClazz> existing = courseClazzRepository.findByCourseId(courseId);
        Set<Long> existingIds = existing.stream().map(CourseClazz::getClazzId).collect(Collectors.toSet());
        List<CourseClazz> removed = existing.stream()
                .filter(relation -> !target.contains(relation.getClazzId()))
                .toList();
        if (!removed.isEmpty()) {
            courseClazzRepository.deleteAll(removed);
            courseClazzRepository.flush();
        }
        for (Long clazzId : target) {
            if (!existingIds.contains(clazzId)) {
                CourseClazz relation = new CourseClazz();
                relation.setCourseId(courseId);
                relation.setClazzId(clazzId);
                courseClazzRepository.save(relation);
            }
        }
    }

    private Set<Long> validateClazzIds(List<Long> clazzIds) {
        Set<Long> target = new LinkedHashSet<>();
        for (Long clazzId : clazzIds) {
            if (clazzId == null) {
                continue;
            }
            if (!clazzRepository.existsById(clazzId)) {
                throw new BizException("所选班级不存在");
            }
            target.add(clazzId);
        }
        return target;
    }

    @Transactional
    public void delete(Long id) {
        Course course = requireCourse(id);
        if (assignmentRepository.countByCourseId(id) > 0) {
            throw new BizException("该课程下已有作业，无法直接删除");
        }
        courseClazzRepository.deleteByCourseId(id);
        courseRepository.delete(course);
    }

    public List<UserView> roster(Long courseId) {
        requireManageable(courseId);
        return studentsOfCourse(courseId).stream().map(authService::toView).toList();
    }

    public List<User> studentsOfCourse(Long courseId) {
        List<Long> clazzIds = courseClazzRepository.findByCourseId(courseId).stream()
                .map(CourseClazz::getClazzId).toList();
        if (clazzIds.isEmpty()) {
            return List.of();
        }
        return userRepository.findByClazzIdInAndRole(clazzIds, Role.STUDENT);
    }

    public List<Long> studentIdsOfCourse(Long courseId) {
        return studentsOfCourse(courseId).stream().map(User::getId).toList();
    }

    private CourseView toView(Course course) {
        User teacher = userRepository.findById(course.getTeacherId()).orElse(null);
        String teacherName = teacher == null ? "未分配" : teacher.getRealName();
        String majorName = course.getMajorId() == null ? "通识课程"
                : majorRepository.findById(course.getMajorId()).map(Major::getName).orElse("-");
        List<CourseClazz> relations = courseClazzRepository.findByCourseId(course.getId());
        List<Long> clazzIds = new ArrayList<>();
        List<String> clazzNames = new ArrayList<>();
        for (CourseClazz relation : relations) {
            clazzIds.add(relation.getClazzId());
            clazzRepository.findById(relation.getClazzId())
                    .ifPresent(clazz -> clazzNames.add(clazz.getName()));
        }
        long studentCount = clazzIds.isEmpty() ? 0
                : userRepository.findByClazzIdInAndRole(clazzIds, Role.STUDENT).size();
        return new CourseView(course.getId(), course.getCode(), course.getName(), course.getCredit(),
                course.getHours(), course.getSemester(), course.getTeacherId(), teacherName,
                course.getMajorId(), majorName, course.getIntro(), course.getStatus(),
                clazzIds, clazzNames, studentCount, assignmentRepository.countByCourseId(course.getId()),
                course.getCreateTime());
    }

    /**
     * 课程 -> 学生人数，供统计模块复用，避免重复查询。
     */
    public Map<Long, Long> studentCountByCourse(List<Course> courses) {
        return courses.stream().collect(Collectors.toMap(Course::getId,
                course -> (long) studentIdsOfCourse(course.getId()).size()));
    }

    public Function<Long, String> courseNameResolver() {
        Map<Long, String> names = courseRepository.findAll().stream()
                .collect(Collectors.toMap(Course::getId, Course::getName));
        return id -> names.getOrDefault(id, "-");
    }
}
