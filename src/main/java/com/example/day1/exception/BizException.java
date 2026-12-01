package com.example.day1.exception;

/**
 * 业务异常：携带 HTTP 语义状态码，由全局异常处理器统一转成 Result 返回。
 */
public class BizException extends RuntimeException {

    private final Integer code;

    public BizException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }

    /** 未登录 / token 无效 */
    public static BizException unauthorized(String message) {
        return new BizException(401, message);
    }

    /** 已登录但权限不足 */
    public static BizException forbidden(String message) {
        return new BizException(403, message);
    }

    /** 资源不存在 */
    public static BizException notFound(String message) {
        return new BizException(404, message);
    }

    /** 参数错误 */
    public static BizException badRequest(String message) {
        return new BizException(400, message);
    }
}
