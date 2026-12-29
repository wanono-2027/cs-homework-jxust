package com.jxust.homework.controller;

import com.jxust.homework.common.ApiResponse;
import com.jxust.homework.common.RequireRole;
import com.jxust.homework.dto.Dtos.AnnouncementForm;
import com.jxust.homework.dto.Dtos.AnnouncementView;
import com.jxust.homework.entity.Role;
import com.jxust.homework.service.AnnouncementService;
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
@RequestMapping("/api/announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @GetMapping
    public ApiResponse<List<AnnouncementView>> list() {
        return ApiResponse.ok(announcementService.list());
    }

    @PostMapping
    @RequireRole({Role.ADMIN, Role.TEACHER})
    public ApiResponse<AnnouncementView> create(@Valid @RequestBody AnnouncementForm form) {
        return ApiResponse.ok(announcementService.create(form));
    }

    @PutMapping("/{id}")
    @RequireRole({Role.ADMIN, Role.TEACHER})
    public ApiResponse<AnnouncementView> update(@PathVariable Long id, @Valid @RequestBody AnnouncementForm form) {
        return ApiResponse.ok(announcementService.update(id, form));
    }

    @DeleteMapping("/{id}")
    @RequireRole({Role.ADMIN, Role.TEACHER})
    public ApiResponse<Void> delete(@PathVariable Long id) {
        announcementService.delete(id);
        return ApiResponse.ok();
    }
}
