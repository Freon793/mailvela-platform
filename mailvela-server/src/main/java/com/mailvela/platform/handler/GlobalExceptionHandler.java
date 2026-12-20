package com.mailvela.platform.handler;

import com.mailvela.platform.enums.ErrorCode;
import com.mailvela.platform.exception.BusinessException;
import com.mailvela.platform.vo.ApiError;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.util.StringUtils;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * REST 接口全局异常处理器。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> handleBusinessException(BusinessException exception) {
        ErrorCode errorCode = exception.getErrorCode();

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(new ApiError(errorCode.getMessage()));
    }

    // 请求体已成功解析。ApiError 只提供一条提示，优先使用字段级校验消息。
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException exception
    ) {
        var result = exception.getBindingResult();
        ObjectError error = result.getFieldError();
        if (error == null) {
            error = result.getGlobalError();
        }
        String message = error == null ? null : error.getDefaultMessage();
        return ResponseEntity.badRequest().body(new ApiError(
                StringUtils.hasText(message) ? message : "请求参数不合法"));
    }

    // 反序列化在 Bean Validation 之前发生。解析异常可能包含原始输入和内部类型名。
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadableBody() {
        return ResponseEntity.badRequest().body(new ApiError("请求体缺失或格式错误"));
    }
}
