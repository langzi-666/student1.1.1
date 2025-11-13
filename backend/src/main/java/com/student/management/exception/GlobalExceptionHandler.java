package com.student.management.exception;

import com.student.management.vo.ResultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletResponse;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 统一处理所有异常，返回统一的响应格式
 * 
 * @author Student Management System
 * @version 1.0
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    /**
     * 处理业务异常
     * 
     * @param e 业务异常
     * @return 错误响应
     */
    @ExceptionHandler(BusinessException.class)
    public ResultVO<Object> handleBusinessException(BusinessException e, HttpServletResponse response) {
        log.error("业务异常: {}", e.getMessage());
        // 根据业务异常的错误码设置HTTP状态码
        if (e.getCode() == 401) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
        }
        return ResultVO.error(e.getCode(), e.getMessage());
    }
    
    /**
     * 处理参数校验异常（@Valid注解）
     * 
     * @param e 参数校验异常
     * @return 错误响应
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResultVO<Object> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        String errorMessage = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.error("参数校验失败: {}", errorMessage);
        return ResultVO.error(400, "参数校验失败: " + errorMessage);
    }
    
    /**
     * 处理参数绑定异常（@Validated注解）
     * 
     * @param e 参数绑定异常
     * @return 错误响应
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResultVO<Object> handleBindException(BindException e) {
        String errorMessage = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.error("参数绑定失败: {}", errorMessage);
        return ResultVO.error(400, "参数绑定失败: " + errorMessage);
    }
    
    /**
     * 处理约束违反异常
     * 
     * @param e 约束违反异常
     * @return 错误响应
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResultVO<Object> handleConstraintViolationException(ConstraintViolationException e) {
        String errorMessage = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));
        log.error("约束违反: {}", errorMessage);
        return ResultVO.error(400, "参数校验失败: " + errorMessage);
    }
    
    /**
     * 处理IllegalArgumentException异常
     * 
     * @param e 非法参数异常
     * @return 错误响应
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResultVO<Object> handleIllegalArgumentException(IllegalArgumentException e) {
        log.error("非法参数: {}", e.getMessage());
        return ResultVO.error(400, "参数错误: " + e.getMessage());
    }
    
    /**
     * 处理空指针异常
     * 
     * @param e 空指针异常
     * @return 错误响应
     */
    @ExceptionHandler(NullPointerException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResultVO<Object> handleNullPointerException(NullPointerException e) {
        log.error("空指针异常: ", e);
        return ResultVO.error(500, "系统错误：数据为空，请检查操作是否合法");
    }
    
    /**
     * 处理数据完整性异常（数据库约束违反）
     * 
     * @param e 数据完整性异常
     * @return 错误响应
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResultVO<Object> handleDataIntegrityViolationException(DataIntegrityViolationException e) {
        log.error("数据完整性异常: ", e);
        
        String message = e.getMessage();
        if (message != null) {
            // 检查是否是唯一约束违反
            if (message.contains("Duplicate entry") || message.contains("UNIQUE constraint")) {
                if (message.contains("student_no")) {
                    return ResultVO.error(400, "学号已存在，请使用其他学号");
                } else if (message.contains("class_no")) {
                    return ResultVO.error(400, "班级编号已存在，请使用其他班级编号");
                }
                return ResultVO.error(400, "数据已存在，请检查输入内容");
            }
            
            // 检查是否是外键约束违反
            if (message.contains("foreign key constraint") || message.contains("FOREIGN KEY constraint")) {
                return ResultVO.error(400, "存在关联数据，无法删除");
            }
        }
        
        return ResultVO.error(400, "数据完整性错误，请检查输入内容");
    }
    
    /**
     * 处理JSON解析异常
     * 
     * @param e JSON解析异常
     * @return 错误响应
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResultVO<Object> handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        String message = e.getMessage();
        log.error("JSON解析失败: {}", message);
        
        // 提取更友好的错误信息
        if (message != null) {
            if (message.contains("Unexpected character")) {
                return ResultVO.error(400, "请求格式错误：JSON格式不正确，请检查请求体内容");
            }
            if (message.contains("Required request body is missing")) {
                return ResultVO.error(400, "请求格式错误：缺少请求体");
            }
            if (message.contains("Cannot deserialize")) {
                return ResultVO.error(400, "请求格式错误：数据类型不匹配，请检查参数类型");
            }
        }
        
        return ResultVO.error(400, "请求格式错误：无法解析JSON数据");
    }
    
    /**
     * 处理所有其他异常
     * 
     * @param e 异常
     * @return 错误响应
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResultVO<Object> handleException(Exception e) {
        log.error("系统异常: ", e);
        
        // 对于未知异常，不暴露详细错误信息给前端
        String message = "系统异常，请稍后重试";
        if (e.getMessage() != null && e.getMessage().contains("SQL")) {
            message = "数据库操作失败，请检查数据是否正确";
        }
        
        return ResultVO.error(500, message);
    }
}

