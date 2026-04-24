package com.xxx.community.common.utils;

import cn.hutool.crypto.digest.DigestUtil;

/**
 * 密码工具类
 * 用于密码的加密和校验（MD5方式）
 */
public class PasswordUtil {

    /**
     * 使用MD5算法加密密码
     * @param password 原始密码
     * @return 加密后的密码（32位小写MD5）
     */
    public static String encrypt(String password) {
        return DigestUtil.md5Hex(password);
    }

    /**
     * 校验密码是否匹配
     * @param rawPassword 原始密码
     * @param encodedPassword 加密后的密码
     * @return 是否匹配
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        return DigestUtil.md5Hex(rawPassword).equals(encodedPassword);
    }
}
