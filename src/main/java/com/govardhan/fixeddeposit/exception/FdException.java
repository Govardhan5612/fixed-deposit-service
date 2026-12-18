package com.govardhan.fixeddeposit.exception;

import com.govardhan.fixeddeposit.dto.FieldErrorResponse;
import org.springframework.http.HttpStatus;

import java.util.List;

public class FdException extends RuntimeException{
    private final String reasonCode;
    private final String rejectType;
    private final String transactionRef;
    private final HttpStatus status;
    private final List<FieldErrorResponse> errors;

    public String getReasonCode() {
        return reasonCode;
    }

    public String getRejectType() {
        return rejectType;
    }

    public String getTransactionRef() {
        return transactionRef;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public List<FieldErrorResponse> getErrors() {
        return errors;
    }

    public FdException(String reasonCode, String message, String rejectType, String transactionRef, HttpStatus status, List<FieldErrorResponse> errors ){

        super(message);
        this.reasonCode = reasonCode;
        this.rejectType = rejectType;
        this.transactionRef = transactionRef;
        this.status = status;
        this.errors = errors;
    }

    public FdException(String reasonCode, String message, String rejectType, String transactionRef, HttpStatus status) {

        this(reasonCode, message, rejectType,
                transactionRef, status, List.of());
    }
}
