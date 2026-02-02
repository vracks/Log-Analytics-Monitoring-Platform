package com.lamp.common.exception;

import com.lamp.common.dto.ErrorDetails;
import lombok.Getter;

import java.util.List;

/**
 * Exception thrown when validation fails.
 */
@Getter
public class ValidationException extends BaseException {

    private final List<ErrorDetails.FieldError> fieldErrors;

    public ValidationException(String message) {
        super(ErrorCode.VALIDATION_ERROR, message);
        this.fieldErrors = null;
    }

    public ValidationException(List<ErrorDetails.FieldError> fieldErrors) {
        super(ErrorCode.VALIDATION_ERROR);
        this.fieldErrors = fieldErrors;
    }

    public ValidationException(String field, String message) {
        super(ErrorCode.VALIDATION_ERROR, message);
        this.fieldErrors = List.of(
                ErrorDetails.FieldError.builder()
                        .field(field)
                        .message(message)
                        .build()
        );
    }

    public ValidationException(String field, String message, Object rejectedValue) {
        super(ErrorCode.VALIDATION_ERROR, message);
        this.fieldErrors = List.of(
                ErrorDetails.FieldError.builder()
                        .field(field)
                        .message(message)
                        .rejectedValue(rejectedValue)
                        .build()
        );
    }
}
