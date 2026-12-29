package com.jxust.homework.controller;

import com.jxust.homework.common.ApiResponse;
import com.jxust.homework.common.RequireRole;
import com.jxust.homework.dto.Dtos.ClazzForm;
import com.jxust.homework.dto.Dtos.ClazzView;
import com.jxust.homework.entity.Role;
import com.jxust.homework.service.ClazzService;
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
@RequestMapping("/api/classes")
public class ClazzController {

    private final ClazzService clazzService;

    public ClazzController(ClazzService clazzService) {
        this.clazzService = clazzService;
    }

    @GetMapping
    public ApiResponse<List<ClazzView>> list(@RequestParam(required = false) Long majorId) {
        return ApiResponse.ok(clazzService.list(majorId));
    }

    @PostMapping
    @RequireRole(Role.ADMIN)
    public ApiResponse<ClazzView> create(@Valid @RequestBody ClazzForm form) {
        return ApiResponse.ok(clazzService.create(form));
    }

    @PutMapping("/{id}")
    @RequireRole(Role.ADMIN)
    public ApiResponse<ClazzView> update(@PathVariable Long id, @Valid @RequestBody ClazzForm form) {
        return ApiResponse.ok(clazzService.update(id, form));
    }

    @DeleteMapping("/{id}")
    @RequireRole(Role.ADMIN)
    public ApiResponse<Void> delete(@PathVariable Long id) {
        clazzService.delete(id);
        return ApiResponse.ok();
    }
}
