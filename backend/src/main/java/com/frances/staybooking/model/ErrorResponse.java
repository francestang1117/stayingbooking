package com.frances.staybooking.model;

public record ErrorResponse(
        String message,
        String error
) {
}
