package com.jxust.homework.controller;

import com.jxust.homework.common.ApiResponse;
import com.jxust.homework.common.RequireRole;
import com.jxust.homework.dto.Dtos.MajorForm;
import com.jxust.homework.dto.Dtos.MajorView;
import com.jxust.homework.entity.Role;
import com.jxust.homework.service.MajorService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/majors")
public class MajorController {

    private final MajorService majorService;

    public MajorController(MajorService majorService) {
        this.majorService = majorService;
    }

    @GetMapping
    public ApiResponse<List<MajorView>> list() {
        return ApiResponse.ok(majorService.list());
    }

    @PostMapping
    @RequireRole(Role.ADMIN)
    public ApiResponse<MajorView> create(@Valid @RequestBody MajorForm form) {
        return ApiResponse.ok(majorService.create(form));
    }

    @PutMapping("/{id}")
    @RequireRole(Role.ADMIN)
    public ApiResponse<MajorView> update(@PathVariable Long id, @Valid @RequestBody MajorForm form) {
        return ApiResponse.ok(majorService.update(id, form));
    }

    @DeleteMapping("/{id}")
    @RequireRole(Role.ADMIN)
    public ApiResponse<Void> delete(@PathVariable Long id) {
        majorService.delete(id);
        return ApiResponse.ok();
    }
}
