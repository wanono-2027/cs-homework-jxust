package com.jxust.homework.controller;

import com.jxust.homework.common.ApiResponse;
import com.jxust.homework.common.UserContext;
import com.jxust.homework.dto.Dtos.ChangePasswordRequest;
import com.jxust.homework.dto.Dtos.LoginRequest;
import com.jxust.homework.dto.Dtos.LoginResponse;
import com.jxust.homework.dto.Dtos.ProfileForm;
import com.jxust.homework.dto.Dtos.RegisterRequest;
import com.jxust.homework.dto.Dtos.UserView;
import com.jxust.homework.service.AuthService;
import com.jxust.homework.service.ClazzService;
import com.jxust.homework.service.MajorService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final ClazzService clazzService;
    private final MajorService majorService;

    public AuthController(AuthService authService, ClazzService clazzService, MajorService majorService) {
        this.authService = authService;
        this.clazzService = clazzService;
        this.majorService = majorService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @PostMapping("/register")
    public ApiResponse<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok(authService.register(request));
    }

    @GetMapping("/register-options")
    public ApiResponse<Map<String, Object>> registerOptions() {
        Map<String, Object> options = new LinkedHashMap<>();
        options.put("majors", majorService.list());
        options.put("clazzes", clazzService.list(null));
        return ApiResponse.ok(options);
    }

    @GetMapping("/me")
    public ApiResponse<UserView> me() {
        return ApiResponse.ok(authService.currentUser());
    }

    @PutMapping("/profile")
    public ApiResponse<UserView> updateProfile(@Valid @RequestBody ProfileForm form) {
        return ApiResponse.ok(authService.updateProfile(form));
    }

    @PutMapping("/password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(request);
        return ApiResponse.ok();
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        UserContext.clear();
        return ApiResponse.ok();
    }
}
