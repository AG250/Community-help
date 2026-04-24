package com.xxx.community.common.exception;

import com.xxx.community.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 统一处理项目中的各类异常，返回统一的错误响应
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常
     * @param e 业务异常
     * @return 错误响应结果
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<?> handleBusinessException(BusinessException e) {
        log.error("业务异常: {}", e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理参数校验异常（@Valid校验失败）
     * @param e 参数校验异常
     * @return 错误响应结果
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.error("参数校验异常: {}", message);
        return Result.error(400, message);
    }

    /**
     * 处理参数绑定异常
     * @param e 参数绑定异常
     * @return 错误响应结果
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleBindException(BindException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.error("参数绑定异常: {}", message);
        return Result.error(400, message);
    }

    /**
     * 处理数据库重复键异常（Spring）
     * @param e 重复键异常
     * @return 错误响应结果
     */
    @ExceptionHandler(DuplicateKeyException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<?> handleDuplicateKeyException(DuplicateKeyException e) {
        log.error("数据库重复键异常: {}", e.getMessage());
        String message = extractDuplicateMessage(e.getMessage());
        return Result.error(message);
    }

    /**
     * 处理数据库完整性约束异常
     * @param e SQL完整性约束异常
     * @return 错误响应结果
     */
    @ExceptionHandler(SQLIntegrityConstraintViolationException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<?> handleSQLIntegrityConstraintViolationException(SQLIntegrityConstraintViolationException e) {
        log.error("数据库完整性约束异常: {}", e.getMessage());
        String message = extractDuplicateMessage(e.getMessage());
        return Result.error(message);
    }

    /**
     * 从异常信息中提取重复字段的友好提示
     * @param errorMessage 异常信息
     * @return 友好的错误提示
     */
    private String extractDuplicateMessage(String errorMessage) {
        if (errorMessage == null) {
            return "数据已存在，请勿重复提交";
        }
        String lowerMsg = errorMessage.toLowerCase();
        if (lowerMsg.contains("uk_id_card") || lowerMsg.contains("id_card")) {
            return "该身份证号已被认证，请勿重复认证";
        }
        if (lowerMsg.contains("uk_phone") || lowerMsg.contains("phone")) {
            return "该手机号已被注册";
        }
        if (lowerMsg.contains("uk_username") || lowerMsg.contains("username")) {
            return "该用户名已被注册";
        }
        if (lowerMsg.contains("uk_user_activity")) {
            return "您已报名该活动，请勿重复报名";
        }
        if (lowerMsg.contains("uk_user_post")) {
            return "您已点赞过该帖子";
        }
        if (lowerMsg.contains("uk_name")) {
            return "该名称已存在";
        }
        return "数据已存在，请勿重复提交";
    }

    /**
     * 处理系统异常
     * @param e 系统异常
     * @return 错误响应结果
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<?> handleException(Exception e) {
        log.error("系统异常: ", e);
        return Result.error("系统异常，请稍后重试");
    }
}
