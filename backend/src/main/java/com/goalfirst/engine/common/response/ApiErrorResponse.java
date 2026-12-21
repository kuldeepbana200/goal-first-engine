package com.goalfirst.engine.common.response;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String errorCode,
        String message,
        List<FieldValidationError> fieldErrors) {

    public record FieldValidationError(String field, String message) {
    }
}
