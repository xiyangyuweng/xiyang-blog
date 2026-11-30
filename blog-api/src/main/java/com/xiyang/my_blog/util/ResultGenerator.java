//负责快速创建统一的 Result 响应对象，避免每个 Controller 都手动设置业务码、消息和 data


package com.xiyang.my_blog.util;

import org.springframework.util.StringUtils;

// 统一响应生成工具，返回带泛型的 Result。
public final class ResultGenerator {

    // 默认成功提示。
    private static final String DEFAULT_SUCCESS_MESSAGE = "SUCCESS";

    // 默认失败提示。
    private static final String DEFAULT_FAIL_MESSAGE = "FAIL";

    // 成功业务码。
    private static final int SUCCESS_CODE = 200;

    // 参数错误业务码。
    private static final int BAD_REQUEST_CODE = 400;

    // 创建没有业务数据的成功响应。
    public static <T> Result<T> genSuccessResult() {
        return new Result<>(SUCCESS_CODE, DEFAULT_SUCCESS_MESSAGE);
    }

    // 创建带有业务数据的成功响应。
    public static <T> Result<T> genSuccessResult(T data) {
        Result<T> result = new Result<>(SUCCESS_CODE, DEFAULT_SUCCESS_MESSAGE);
        result.setData(data);
        return result;
    }

    // 创建带自定义提示和业务数据的成功响应。
    public static <T> Result<T> genSuccessResult(String message, T data) {
        Result<T> result = new Result<>(SUCCESS_CODE, message);
        result.setData(data);
        return result;
    }

    // 创建参数错误响应。
    public static <T> Result<T> genFailResult(String message) {
        String resultMessage = StringUtils.hasText(message)
                ? message
                : DEFAULT_FAIL_MESSAGE;

        return new Result<>(BAD_REQUEST_CODE, resultMessage);
    }

    // 创建指定业务码的错误响应。
    public static <T> Result<T> genErrorResult(int code, String message) {
        String resultMessage = StringUtils.hasText(message)
                ? message
                : DEFAULT_FAIL_MESSAGE;

        return new Result<>(code, resultMessage);
    }
}
