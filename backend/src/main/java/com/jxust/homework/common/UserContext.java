package com.jxust.homework.common;

import com.jxust.homework.entity.Role;

/**
 * 当前登录用户上下文（由 AuthInterceptor 写入，请求结束后清理）。
 */
public final class UserContext {

    public record CurrentUser(Long id, String username, Role role) {
    }

    private static final ThreadLocal<CurrentUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(CurrentUser user) {
        HOLDER.set(user);
    }

    public static CurrentUser get() {
        CurrentUser user = HOLDER.get();
        if (user == null) {
            throw new BizException(401, "未登录或登录已过期");
        }
        return user;
    }

    public static Long id() {
        return get().id();
    }

    public static Role role() {
        return get().role();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
