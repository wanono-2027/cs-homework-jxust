package com.jxust.homework.controller;

import com.jxust.homework.common.ApiResponse;
import com.jxust.homework.common.RequireRole;
import com.jxust.homework.dto.Dtos.CourseForm;
import com.jxust.homework.dto.Dtos.CourseView;
import com.jxust.homework.dto.Dtos.UserView;
import com.jxust.homework.entity.Role;
import com.jxust.homework.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ApiResponse<List<CourseView>> list(@RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) String semester,
                                              @RequestParam(required = false) Long teacherId) {
        return ApiResponse.ok(courseService.list(keyword, semester, teacherId));
    }

    @GetMapping("/mine")
    public ApiResponse<List<CourseView>> mine() {
        return ApiResponse.ok(courseService.myCourses());
    }

    @GetMapping("/{id}")
    public ApiResponse<CourseView> detail(@PathVariable Long id) {
        return ApiResponse.ok(courseService.detail(id));
    }

    @GetMapping("/{id}/students")
    public ApiResponse<List<UserView>> students(@PathVariable Long id) {
        return ApiResponse.ok(courseService.roster(id));
    }

    @PostMapping
    @RequireRole(Role.ADMIN)
    public ApiResponse<CourseView> create(@Valid @RequestBody CourseForm form) {
        return ApiResponse.ok(courseService.create(form));
    }

    @PutMapping("/{id}")
    @RequireRole({Role.ADMIN, Role.TEACHER})
    public ApiResponse<CourseView> update(@PathVariable Long id, @Valid @RequestBody CourseForm form) {
        return ApiResponse.ok(courseService.update(id, form));
    }

    @DeleteMapping("/{id}")
    @RequireRole(Role.ADMIN)
    public ApiResponse<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return ApiResponse.ok();
    }
}
