package com.jxust.homework.service;

import com.jxust.homework.common.BizException;
import com.jxust.homework.common.PageResult;
import com.jxust.homework.common.UserContext;
import com.jxust.homework.dto.Dtos.UserForm;
import com.jxust.homework.dto.Dtos.UserView;
import com.jxust.homework.entity.Clazz;
import com.jxust.homework.entity.Role;
import com.jxust.homework.entity.User;
import com.jxust.homework.repository.CourseRepository;
import com.jxust.homework.repository.SubmissionRepository;
import com.jxust.homework.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private static final String DEFAULT_PASSWORD = "123456";

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final SubmissionRepository submissionRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;

    public UserService(UserRepository userRepository, CourseRepository courseRepository,
                       SubmissionRepository submissionRepository, PasswordEncoder passwordEncoder,
                       AuthService authService) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.submissionRepository = submissionRepository;
        this.passwordEncoder = passwordEncoder;
        this.authService = authService;
    }

    public PageResult<UserView> page(Role role, Long clazzId, String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), size);
        Page<User> result = userRepository.search(role, clazzId, keyword == null ? "" : keyword.trim(), pageable);
        List<UserView> views = result.getContent().stream().map(authService::toView).toList();
        return new PageResult<>(views, result.getTotalElements(), page, size);
    }

    public List<UserView> options(Role role) {
        return userRepository.findByRole(role).stream().map(authService::toView).toList();
    }

    @Transactional
    public UserView create(UserForm form) {
        if (userRepository.existsByUsername(form.username().trim())) {
            throw new BizException("用户名已存在");
        }
        if (form.role() == Role.STUDENT && form.clazzId() == null) {
            throw new BizException("学生账号必须指定所属班级");
        }
        User user = new User();
        applyForm(user, form);
        user.setPassword(passwordEncoder.encode(
                form.password() == null || form.password().isBlank() ? DEFAULT_PASSWORD : form.password()));
        user.setStatus(form.status() == null ? 1 : form.status());
        return authService.toView(userRepository.save(user));
    }

    @Transactional
    public UserView update(Long id, UserForm form) {
        User user = userRepository.findById(id).orElseThrow(() -> new BizException("用户不存在"));
        if (!user.getUsername().equals(form.username().trim())
                && userRepository.existsByUsername(form.username().trim())) {
            throw new BizException("用户名已存在");
        }
        if (form.role() == Role.STUDENT && form.clazzId() == null) {
            throw new BizException("学生账号必须指定所属班级");
        }
        applyForm(user, form);
        if (form.status() != null) {
            user.setStatus(form.status());
        }
        if (form.password() != null && !form.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(form.password()));
        }
        return authService.toView(userRepository.save(user));
    }

    private void applyForm(User user, UserForm form) {
        user.setUsername(form.username().trim());
        user.setRealName(form.realName().trim());
        user.setRole(form.role());
        user.setUserNo(form.userNo());
        user.setEmail(form.email());
        user.setPhone(form.phone());
        user.setClazzId(form.role() == Role.STUDENT ? form.clazzId() : null);
    }

    @Transactional
    public void resetPassword(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new BizException("用户不存在"));
        user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
        userRepository.save(user);
    }

    @Transactional
    public UserView toggleStatus(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new BizException("用户不存在"));
        if (id.equals(UserContext.id())) {
            throw new BizException("不能停用当前登录账号");
        }
        user.setStatus(user.getStatus() != null && user.getStatus() == 1 ? 0 : 1);
        return authService.toView(userRepository.save(user));
    }

    @Transactional
    public void delete(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new BizException("用户不存在"));
        if (id.equals(UserContext.id())) {
            throw new BizException("不能删除当前登录账号");
        }
        if (user.getRole() == Role.TEACHER && !courseRepository.findByTeacherIdOrderByIdDesc(id).isEmpty()) {
            throw new BizException("该教师存在任课课程，请先调整课程负责人");
        }
        if (user.getRole() == Role.STUDENT) {
            long submissionCount = submissionRepository.findByStudentIdOrderBySubmitTimeDesc(id).size();
            if (submissionCount > 0) {
                throw new BizException("该学生存在 " + submissionCount + " 条作业提交记录，无法删除");
            }
        }
        if (user.getRole() == Role.ADMIN && userRepository.countByRole(Role.ADMIN) <= 1) {
            throw new BizException("系统至少需要保留一名管理员");
        }
        userRepository.delete(user);
    }
}
