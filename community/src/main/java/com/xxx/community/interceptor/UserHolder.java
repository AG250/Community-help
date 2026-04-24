package com.xxx.community.interceptor;

import lombok.Data;

/**
 * 用户信息持有者
 * 使用ThreadLocal存储当前请求的用户信息
 */
@Data
public class UserHolder {
    /** 线程本地变量，存储当前用户信息 */
    private static final ThreadLocal<UserInfo> userThreadLocal = new ThreadLocal<>();

    /**
     * 设置当前用户信息
     * @param user 用户信息
     */
    public static void setUser(UserInfo user) {
        userThreadLocal.set(user);
    }

    /**
     * 获取当前用户信息
     * @return 用户信息
     */
    public static UserInfo getUser() {
        return userThreadLocal.get();
    }

    /**
     * 获取当前用户ID
     * @return 用户ID
     */
    public static Long getUserId() {
        UserInfo user = userThreadLocal.get();
        return user != null ? user.getId() : null;
    }

    /**
     * 移除当前用户信息
     * 必须在请求结束后调用，防止内存泄漏
     */
    public static void removeUser() {
        userThreadLocal.remove();
    }

    /**
     * 用户信息内部类
     */
    @Data
    public static class UserInfo {
        /** 用户ID */
        private Long id;

        /** 用户名 */
        private String username;

        /** 用户角色 */
        private Integer role;

        /**
         * 构造用户信息
         * @param id 用户ID
         * @param username 用户名
         * @param role 用户角色
         */
        public UserInfo(Long id, String username, Integer role) {
            this.id = id;
            this.username = username;
            this.role = role;
        }
    }
}
