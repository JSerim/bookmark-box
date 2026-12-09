package com.bookmarkbox.backend.common;

import java.util.List;

public record ErrorResponse(
        String code,
        String message,
        List<ErrorResponse.FieldErrorDetail> errors
) {
    public record FieldErrorDetail(String field, String message) {}
}
