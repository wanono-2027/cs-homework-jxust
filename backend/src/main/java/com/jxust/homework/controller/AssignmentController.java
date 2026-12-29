package com.jxust.homework.controller;

import com.jxust.homework.common.ApiResponse;
import com.jxust.homework.common.RequireRole;
import com.jxust.homework.dto.Dtos.AssignmentForm;
import com.jxust.homework.dto.Dtos.AssignmentView;
import com.jxust.homework.entity.Role;
import com.jxust.homework.service.AssignmentService;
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
@RequestMapping("/api/assignments")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping
    public ApiResponse<List<AssignmentView>> list(@RequestParam Long courseId) {
        return ApiResponse.ok(assignmentService.listByCourse(courseId));
    }

    @GetMapping("/mine")
    public ApiResponse<List<AssignmentView>> mine() {
        return ApiResponse.ok(assignmentService.mine());
    }

    @GetMapping("/{id}")
    public ApiResponse<AssignmentView> detail(@PathVariable Long id) {
        return ApiResponse.ok(assignmentService.detail(id));
    }

    @PostMapping
    @RequireRole({Role.ADMIN, Role.TEACHER})
    public ApiResponse<AssignmentView> create(@Valid @RequestBody AssignmentForm form) {
        return ApiResponse.ok(assignmentService.create(form));
    }

    @PutMapping("/{id}")
    @RequireRole({Role.ADMIN, Role.TEACHER})
    public ApiResponse<AssignmentView> update(@PathVariable Long id, @Valid @RequestBody AssignmentForm form) {
        return ApiResponse.ok(assignmentService.update(id, form));
    }

    @PutMapping("/{id}/publish")
    @RequireRole({Role.ADMIN, Role.TEACHER})
    public ApiResponse<AssignmentView> publish(@PathVariable Long id) {
        return ApiResponse.ok(assignmentService.publish(id));
    }

    @PutMapping("/{id}/close")
    @RequireRole({Role.ADMIN, Role.TEACHER})
    public ApiResponse<AssignmentView> close(@PathVariable Long id) {
        return ApiResponse.ok(assignmentService.close(id));
    }

    @DeleteMapping("/{id}")
    @RequireRole({Role.ADMIN, Role.TEACHER})
    public ApiResponse<Void> delete(@PathVariable Long id) {
        assignmentService.delete(id);
        return ApiResponse.ok();
    }
}
