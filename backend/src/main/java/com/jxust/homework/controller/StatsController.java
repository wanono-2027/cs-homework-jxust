package com.jxust.homework.controller;

import com.jxust.homework.common.ApiResponse;
import com.jxust.homework.common.RequireRole;
import com.jxust.homework.dto.Dtos.AdminDashboard;
import com.jxust.homework.dto.Dtos.StudentDashboard;
import com.jxust.homework.dto.Dtos.TeacherDashboard;
import com.jxust.homework.entity.Role;
import com.jxust.homework.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/admin")
    @RequireRole(Role.ADMIN)
    public ApiResponse<AdminDashboard> admin() {
        return ApiResponse.ok(statsService.adminDashboard());
    }

    @GetMapping("/teacher")
    @RequireRole(Role.TEACHER)
    public ApiResponse<TeacherDashboard> teacher() {
        return ApiResponse.ok(statsService.teacherDashboard());
    }

    @GetMapping("/student")
    @RequireRole(Role.STUDENT)
    public ApiResponse<StudentDashboard> student() {
        return ApiResponse.ok(statsService.studentDashboard());
    }
}
