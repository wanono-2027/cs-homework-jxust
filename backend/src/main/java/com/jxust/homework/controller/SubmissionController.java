package com.jxust.homework.controller;

import com.jxust.homework.common.ApiResponse;
import com.jxust.homework.common.RequireRole;
import com.jxust.homework.dto.Dtos.GradeForm;
import com.jxust.homework.dto.Dtos.SubmissionForm;
import com.jxust.homework.dto.Dtos.SubmissionView;
import com.jxust.homework.entity.Role;
import com.jxust.homework.service.SubmissionService;
import jakarta.validation.Valid;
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
@RequestMapping("/api/submissions")
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping
    @RequireRole(Role.STUDENT)
    public ApiResponse<SubmissionView> submit(@Valid @RequestBody SubmissionForm form) {
        return ApiResponse.ok(submissionService.submit(form));
    }

    @GetMapping("/mine")
    @RequireRole(Role.STUDENT)
    public ApiResponse<List<SubmissionView>> mine() {
        return ApiResponse.ok(submissionService.mySubmissions());
    }

    @GetMapping
    @RequireRole({Role.ADMIN, Role.TEACHER})
    public ApiResponse<List<SubmissionView>> listByAssignment(@RequestParam Long assignmentId) {
        return ApiResponse.ok(submissionService.listByAssignment(assignmentId));
    }

    @GetMapping("/pending")
    @RequireRole(Role.TEACHER)
    public ApiResponse<List<SubmissionView>> pending() {
        return ApiResponse.ok(submissionService.pendingForTeacher());
    }

    @PutMapping("/{id}/grade")
    @RequireRole({Role.ADMIN, Role.TEACHER})
    public ApiResponse<SubmissionView> grade(@PathVariable Long id, @Valid @RequestBody GradeForm form) {
        return ApiResponse.ok(submissionService.grade(id, form));
    }
}
