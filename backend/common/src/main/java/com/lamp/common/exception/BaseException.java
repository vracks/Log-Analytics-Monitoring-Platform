package com.lamp.common.exception;

import lombok.Getter;

/**
 * Base exception class for all LAMP platform exceptions.
 */
@Getter
public class BaseException extends RuntimeException {

    private final ErrorCode errorCode;
    private final String message;
    private final transient Object[] args;

    public BaseException(ErrorCode errorCode) {
        super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
        this.message = errorCode.getDefaultMessage();
        this.args = null;
    }

    public BaseException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.message = message;
        this.args = null;
    }

    public BaseException(ErrorCode errorCode, String message, Object... args) {
        super(String.format(message, args));
        this.errorCode = errorCode;
        this.message = String.format(message, args);
        this.args = args;
    }

    public BaseException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getDefaultMessage(), cause);
        this.errorCode = errorCode;
        this.message = errorCode.getDefaultMessage();
        this.args = null;
    }

    public BaseException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.message = message;
        this.args = null;
    }
}
