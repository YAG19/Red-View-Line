package com.productreview.auth.exception;

import com.productreview.common.exception.BaseException;

public class AuthException extends BaseException {

    private static final String DEFAULT_ERROR_CODE = "AUTH_ERROR";

    public AuthException(String message) {
        super(message, DEFAULT_ERROR_CODE);
    }

    public AuthException(String message, String errorCode) {
        super(message, errorCode);
    }

    public AuthException(String message, Throwable cause) {
        super(message, DEFAULT_ERROR_CODE, cause);
    }

    public AuthException(String message, String errorCode, Throwable cause) {
        super(message, errorCode, cause);
    }
}