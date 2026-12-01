package com.club.exception;

/**
 * 业务异常：Service 层校验不通过时抛出，携带面向用户的中文提示信息。
 * Servlet 层捕获后转换为 JSON 失败响应。
 */
public class BizException extends RuntimeException {

    public BizException(String message) {
        super(message);
    }
}
