package com.xxx.community.common.utils;

import cn.hutool.core.util.StrUtil;

/**
 * 断言工具类
 * 用于在业务逻辑中进行参数校验和条件判断
 */
public class AssertUtil {

    /**
     * 校验字符串是否非空
     * @param str 要校验的字符串
     * @param message 校验失败时的错误消息
     */
    public static void notEmpty(String str, String message) {
        if (StrUtil.isEmpty(str)) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * 校验条件是否为true
     * @param expression 条件表达式
     * @param message 校验失败时的错误消息
     */
    public static void isTrue(boolean expression, String message) {
        if (!expression) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * 校验条件是否为false
     * @param expression 条件表达式
     * @param message 校验失败时的错误消息
     */
    public static void isFalse(boolean expression, String message) {
        if (expression) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * 校验对象是否非null
     * @param obj 要校验的对象
     * @param message 校验失败时的错误消息
     */
    public static void notNull(Object obj, String message) {
        if (obj == null) {
            throw new IllegalArgumentException(message);
        }
    }
}
