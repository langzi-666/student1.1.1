package com.student.management.vo;

import lombok.Data;

/**
 * 统一响应VO类
 * 用于封装所有API的响应数据，提供统一的响应格式
 * 
 * @author Student Management System
 * @version 1.0
 */
@Data
public class ResultVO<T> {
    /**
     * 响应状态码
     * 200: 成功
     * 400: 请求参数错误
     * 401: 未授权
     * 403: 无权限
     * 404: 资源不存在
     * 500: 服务器错误
     */
    private Integer code;
    
    /**
     * 响应消息
     */
    private String message;
    
    /**
     * 响应数据
     */
    private T data;
    
    /**
     * 成功响应（带数据）
     * 
     * @param data 响应数据
     * @return ResultVO对象
     */
    public static <T> ResultVO<T> success(T data) {
        ResultVO<T> result = new ResultVO<>();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }
    
    /**
     * 成功响应（带消息和数据）
     * 
     * @param message 响应消息
     * @param data 响应数据
     * @return ResultVO对象
     */
    public static <T> ResultVO<T> success(String message, T data) {
        ResultVO<T> result = new ResultVO<>();
        result.setCode(200);
        result.setMessage(message);
        result.setData(data);
        return result;
    }
    
    /**
     * 成功响应（仅消息）
     * 
     * @param message 响应消息
     * @return ResultVO对象
     */
    public static <T> ResultVO<T> success(String message) {
        ResultVO<T> result = new ResultVO<>();
        result.setCode(200);
        result.setMessage(message);
        return result;
    }
    
    /**
     * 错误响应
     * 
     * @param message 错误消息
     * @return ResultVO对象
     */
    public static <T> ResultVO<T> error(String message) {
        ResultVO<T> result = new ResultVO<>();
        result.setCode(500);
        result.setMessage(message);
        return result;
    }
    
    /**
     * 错误响应（带状态码）
     * 
     * @param code 状态码
     * @param message 错误消息
     * @return ResultVO对象
     */
    public static <T> ResultVO<T> error(Integer code, String message) {
        ResultVO<T> result = new ResultVO<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}

