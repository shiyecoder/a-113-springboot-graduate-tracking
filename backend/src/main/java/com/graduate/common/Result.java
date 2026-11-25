package com.graduate.common;

import lombok.Data;

/**
 * 统一返回结果类
 */
@Data
public class Result<T> {
    /** 状态码 */
    private int code;
    /** 消息 */
    private String message;
    /** 数据 */
    private T data;

    public Result() {}

    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /** 成功返回（带数据） */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    /** 成功返回（带消息和数据） */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    /** 成功返回（无数据） */
    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    /** 失败返回 */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /** 失败返回（带状态码） */
    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }
}
