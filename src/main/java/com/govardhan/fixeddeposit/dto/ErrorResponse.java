package com.govardhan.fixeddeposit.dto;

import java.util.List;

public class ErrorResponse {

    public String reasonCode;
    public String message;
    public String rejectType;
    public String transactionRef;
    public List<FieldErrorResponse> errors;
}
