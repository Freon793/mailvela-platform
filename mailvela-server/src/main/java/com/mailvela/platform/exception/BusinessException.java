package com.mailvela.platform.exception;

import com.mailvela.platform.enums.ErrorCode;

/**
 * 业务规则校验失败时抛出的异常。
 */
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    /** 保留底层异常以便排查，客户端只接收错误枚举中的提示。 */
    public BusinessException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
