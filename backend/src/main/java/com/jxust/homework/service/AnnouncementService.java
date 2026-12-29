package com.jxust.homework.service;

import com.jxust.homework.common.BizException;
import com.jxust.homework.common.UserContext;
import com.jxust.homework.dto.Dtos.AnnouncementForm;
import com.jxust.homework.dto.Dtos.AnnouncementView;
import com.jxust.homework.entity.Announcement;
import com.jxust.homework.entity.Course;
import com.jxust.homework.entity.CourseClazz;
import com.jxust.homework.entity.Role;
import com.jxust.homework.entity.User;
import com.jxust.homework.repository.AnnouncementRepository;
import com.jxust.homework.repository.CourseClazzRepository;
import com.jxust.homework.repository.CourseRepository;
import com.jxust.homework.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final CourseRepository courseRepository;
    private final CourseClazzRepository courseClazzRepository;
    private final UserRepository userRepository;

    public AnnouncementService(AnnouncementRepository announcementRepository, CourseRepository courseRepository,
                               CourseClazzRepository courseClazzRepository, UserRepository userRepository) {
        this.announcementRepository = announcementRepository;
        this.courseRepository = courseRepository;
        this.courseClazzRepository = courseClazzRepository;
        this.userRepository = userRepository;
    }

    public List<AnnouncementView> list() {
        UserContext.CurrentUser current = UserContext.get();
        List<Announcement> all = announcementRepository.findAllByOrderByTopDescCreateTimeDesc();
        if (current.role() == Role.ADMIN) {
            return all.stream().map(this::toView).toList();
        }
        if (current.role() == Role.TEACHER) {
            List<Long> ownCourseIds = courseRepository.findByTeacherIdOrderByIdDesc(current.id()).stream()
                    .map(Course::getId).toList();
            return all.stream()
                    .filter(a -> "ALL".equals(a.getScope()) || ownCourseIds.contains(a.getCourseId()))
                    .map(this::toView).toList();
        }
        User student = userRepository.findById(current.id()).orElseThrow(() -> new BizException("用户不存在"));
        List<Long> courseIds = student.getClazzId() == null ? List.of()
                : courseClazzRepository.findByClazzId(student.getClazzId()).stream()
                .map(CourseClazz::getCourseId).distinct().toList();
        return all.stream()
                .filter(a -> "ALL".equals(a.getScope()) || courseIds.contains(a.getCourseId()))
                .map(this::toView).toList();
    }

    @Transactional
    public AnnouncementView create(AnnouncementForm form) {
        UserContext.CurrentUser current = UserContext.get();
        String scope = form.scope() == null || form.scope().isBlank() ? "ALL" : form.scope();
        if ("ALL".equals(scope) && current.role() != Role.ADMIN) {
            throw new BizException(403, "只有管理员可以发布全校通知");
        }
        if ("COURSE".equals(scope)) {
            if (form.courseId() == null) {
                throw new BizException("课程通知必须选择课程");
            }
            Course course = courseRepository.findById(form.courseId())
                    .orElseThrow(() -> new BizException("课程不存在"));
            if (current.role() == Role.TEACHER && !course.getTeacherId().equals(current.id())) {
                throw new BizException(403, "只能在本人的课程中发布通知");
            }
        }
        Announcement announcement = new Announcement();
        announcement.setCourseId("COURSE".equals(scope) ? form.courseId() : null);
        announcement.setPublisherId(current.id());
        announcement.setTitle(form.title().trim());
        announcement.setContent(form.content());
        announcement.setScope(scope);
        announcement.setTop(form.top() == null ? 0 : form.top());
        return toView(announcementRepository.save(announcement));
    }

    @Transactional
    public AnnouncementView update(Long id, AnnouncementForm form) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new BizException("通知不存在"));
        requirePublisher(announcement);
        String scope = form.scope() == null || form.scope().isBlank() ? announcement.getScope() : form.scope();
        if ("ALL".equals(scope) && UserContext.role() != Role.ADMIN) {
            throw new BizException(403, "只有管理员可以发布全校通知");
        }
        announcement.setScope(scope);
        announcement.setCourseId("COURSE".equals(scope) ? form.courseId() : null);
        announcement.setTitle(form.title().trim());
        announcement.setContent(form.content());
        announcement.setTop(form.top() == null ? 0 : form.top());
        return toView(announcementRepository.save(announcement));
    }

    @Transactional
    public void delete(Long id) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new BizException("通知不存在"));
        requirePublisher(announcement);
        announcementRepository.delete(announcement);
    }

    private void requirePublisher(Announcement announcement) {
        UserContext.CurrentUser current = UserContext.get();
        if (current.role() != Role.ADMIN && !Objects.equals(announcement.getPublisherId(), current.id())) {
            throw new BizException(403, "只能管理本人发布的通知");
        }
    }

    private AnnouncementView toView(Announcement announcement) {
        User publisher = userRepository.findById(announcement.getPublisherId()).orElse(null);
        String courseName = announcement.getCourseId() == null ? "全校"
                : courseRepository.findById(announcement.getCourseId()).map(Course::getName).orElse("-");
        return new AnnouncementView(announcement.getId(), announcement.getCourseId(), courseName,
                announcement.getTitle(), announcement.getContent(), announcement.getScope(), announcement.getTop(),
                publisher == null ? "系统" : publisher.getRealName(),
                publisher == null ? "-" : publisher.getRole().getLabel(), announcement.getCreateTime());
    }
}
