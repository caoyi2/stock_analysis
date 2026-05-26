package com.example.stocks.handler;// ... existing code ...
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.HashMap;
import java.util.Map;

/**
 * 全局异常处理
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理静态资源未找到异常（如 favicon.ico）
     * 浏览器会自动请求网站图标，缺失时不应打印 ERROR 日志
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Void> handleNoResourceFound(NoResourceFoundException e) {
        // 仅对非 favicon 请求打印警告日志，避免日志污染
        if (e.getMessage() != null && !e.getMessage().contains("favicon.ico")) {
            logger.warn("静态资源未找到: {}", e.getMessage());
        }
        // 返回 404 状态码，告诉浏览器资源不存在
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception e) {
        logger.error("请求处理异常: {}", e.getMessage(), e);

        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", "服务器内部错误: " + e.getMessage());
        return ResponseEntity.internalServerError().body(result);
    }
}
