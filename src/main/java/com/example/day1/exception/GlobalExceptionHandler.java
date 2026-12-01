package com.example.day1.exception;

import com.example.day1.common.Result;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器：统一返回 Result 格式，避免 Spring 默认错误页或裸 500。
 *
 * HTTP 状态码与 body 里的 code 保持一致：
 * 401 未登录 / 403 权限不足 / 400 参数错误 / 404 资源不存在 / 500 内部错误。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public ResponseEntity<Result<Void>> handleBizException(BizException e) {
        return ResponseEntity.status(e.getCode()).body(Result.error(e.getCode(), e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleValidException(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().isEmpty()
                ? "参数校验失败"
                : e.getBindingResult().getFieldErrors().get(0).getField() + " 参数不合法";
        return ResponseEntity.badRequest().body(Result.error(400, msg));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Result<Void>> handleIllegalArgument(IllegalArgumentException e) {
        String msg = e.getMessage() == null ? "参数错误" : e.getMessage();
        return ResponseEntity.badRequest().body(Result.error(400, msg));
    }

    /**
     * 兜底异常：生产环境应记录完整堆栈到 logback 并接入告警，
     * 不要把 e.getMessage() 返回前端，避免泄露内部实现细节。
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleException(Exception e) {
        return ResponseEntity.status(500).body(Result.error(500, "服务器内部错误"));
    }
}
