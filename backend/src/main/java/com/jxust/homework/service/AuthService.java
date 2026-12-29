package com.jxust.homework.service;

import com.jxust.homework.common.BizException;
import com.jxust.homework.common.JwtUtil;
import com.jxust.homework.common.UserContext;
import com.jxust.homework.dto.Dtos.ChangePasswordRequest;
import com.jxust.homework.dto.Dtos.LoginRequest;
import com.jxust.homework.dto.Dtos.LoginResponse;
import com.jxust.homework.dto.Dtos.ProfileForm;
import com.jxust.homework.dto.Dtos.RegisterRequest;
import com.jxust.homework.dto.Dtos.UserView;
import com.jxust.homework.entity.Clazz;
import com.jxust.homework.entity.Major;
import com.jxust.homework.entity.Role;
import com.jxust.homework.entity.User;
import com.jxust.homework.repository.ClazzRepository;
import com.jxust.homework.repository.MajorRepository;
import com.jxust.homework.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final ClazzRepository clazzRepository;
    private final MajorRepository majorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, ClazzRepository clazzRepository,
                       MajorRepository majorRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.clazzRepository = clazzRepository;
        this.majorRepository = majorRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username().trim())
                .orElseThrow(() -> new BizException(400, "用户名或密码错误"));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BizException(400, "用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException(403, "账号已被停用，请联系管理员");
        }
        String token = jwtUtil.generate(user.getId(), user.getUsername(), user.getRole());
        return new LoginResponse(token, toView(user));
    }

    @Transactional
    public LoginResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username().trim())) {
            throw new BizException("用户名已存在，请更换");
        }
        Clazz clazz = clazzRepository.findById(request.clazzId())
                .orElseThrow(() -> new BizException("所选班级不存在"));
        User user = new User();
        user.setUsername(request.username().trim());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRealName(request.realName().trim());
        user.setRole(Role.STUDENT);
        user.setUserNo(request.userNo().trim());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setClazzId(clazz.getId());
        user.setStatus(1);
        userRepository.save(user);
        String token = jwtUtil.generate(user.getId(), user.getUsername(), user.getRole());
        return new LoginResponse(token, toView(user));
    }

    public UserView currentUser() {
        User user = userRepository.findById(UserContext.id())
                .orElseThrow(() -> new BizException(401, "用户不存在"));
        return toView(user);
    }

    @Transactional
    public UserView updateProfile(ProfileForm form) {
        User user = userRepository.findById(UserContext.id())
                .orElseThrow(() -> new BizException(401, "用户不存在"));
        user.setRealName(form.realName().trim());
        user.setEmail(form.email());
        user.setPhone(form.phone());
        return toView(userRepository.save(user));
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        User user = userRepository.findById(UserContext.id())
                .orElseThrow(() -> new BizException(401, "用户不存在"));
        if (!passwordEncoder.matches(request.oldPassword(), user.getPassword())) {
            throw new BizException("原密码不正确");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    public UserView toView(User user) {
        String clazzName = null;
        String majorName = null;
        if (user.getClazzId() != null) {
            Clazz clazz = clazzRepository.findById(user.getClazzId()).orElse(null);
            if (clazz != null) {
                clazzName = clazz.getName();
                majorName = majorRepository.findById(clazz.getMajorId()).map(Major::getName).orElse(null);
            }
        }
        return new UserView(user.getId(), user.getUsername(), user.getRealName(), user.getRole(),
                user.getRole().getLabel(), user.getUserNo(), user.getEmail(), user.getPhone(),
                user.getClazzId(), clazzName, majorName, user.getStatus(), user.getCreateTime());
    }
}
