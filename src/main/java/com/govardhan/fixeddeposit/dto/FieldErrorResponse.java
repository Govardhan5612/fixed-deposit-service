package com.govardhan.fixeddeposit.dto;

public class FieldErrorResponse {
    public String field;
    public String message;
    public FieldErrorResponse(String field, String message) {
        this.field = field;
        this.message = message;
    }
}
