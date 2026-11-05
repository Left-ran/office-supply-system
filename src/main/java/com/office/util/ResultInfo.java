package com.office.util;

import java.io.Serializable;

/**
 * 统一业务处理结果封装
 * Service 层返回该对象，Servlet 据此决定跳转页面或输出提示
 */
public class ResultInfo<T> implements Serializable {

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 提示信息
     */
    private String message;

    /**
     * 业务数据（可选）
     */
    private T data;

    public ResultInfo() {
    }

    public ResultInfo(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public ResultInfo(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    /**
     * 成功（无数据）
     */
    public static <T> ResultInfo<T> ok(String message) {
        return new ResultInfo<>(true, message);
    }

    /**
     * 成功（带数据）
     */
    public static <T> ResultInfo<T> ok(String message, T data) {
        return new ResultInfo<>(true, message, data);
    }

    /**
     * 失败
     */
    public static <T> ResultInfo<T> fail(String message) {
        return new ResultInfo<>(false, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
