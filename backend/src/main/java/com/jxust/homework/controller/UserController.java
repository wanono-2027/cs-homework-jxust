package com.jxust.homework.controller;

import com.jxust.homework.common.ApiResponse;
import com.jxust.homework.common.PageResult;
import com.jxust.homework.common.RequireRole;
import com.jxust.homework.dto.Dtos.UserForm;
import com.jxust.homework.dto.Dtos.UserView;
import com.jxust.homework.entity.Role;
import com.jxust.homework.service.UserService;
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
@RequestMapping("/api/users")
@RequireRole(Role.ADMIN)
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<PageResult<UserView>> page(@RequestParam(required = false) Role role,
                                                  @RequestParam(required = false) Long clazzId,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(userService.page(role, clazzId, keyword, page, size));
    }

    @GetMapping("/options")
    public ApiResponse<List<UserView>> options(@RequestParam(defaultValue = "TEACHER") Role role) {
        return ApiResponse.ok(userService.options(role));
    }

    @PostMapping
    public ApiResponse<UserView> create(@Valid @RequestBody UserForm form) {
        return ApiResponse.ok(userService.create(form));
    }

    @PutMapping("/{id}")
    public ApiResponse<UserView> update(@PathVariable Long id, @Valid @RequestBody UserForm form) {
        return ApiResponse.ok(userService.update(id, form));
    }

    @PutMapping("/{id}/reset-password")
    public ApiResponse<Void> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return ApiResponse.ok();
    }

    @PutMapping("/{id}/status")
    public ApiResponse<UserView> toggleStatus(@PathVariable Long id) {
        return ApiResponse.ok(userService.toggleStatus(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ApiResponse.ok();
    }
}
