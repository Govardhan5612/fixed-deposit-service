package com.govardhan.fixeddeposit.exception;

import com.govardhan.fixeddeposit.constants.FixedDepositConstants;
import com.govardhan.fixeddeposit.controller.FixedDepositController;
import com.govardhan.fixeddeposit.dto.ErrorResponse;
import com.govardhan.fixeddeposit.dto.FieldErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.concurrent.TimeUnit;

@RestControllerAdvice(assignableTypes = FixedDepositController.class)
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(FdException.class)
    public ResponseEntity<ErrorResponse> handleFdException(FdException fdException, HttpServletRequest request){

        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.reasonCode = fdException.getReasonCode();
        errorResponse.message = fdException.getMessage();
        errorResponse.rejectType = fdException.getRejectType();
        errorResponse.errors = fdException.getErrors();
        errorResponse.transactionRef = fdException.getTransactionRef();
        Long startTime = (Long) request.getAttribute("startTime");
        String durationMs = startTime == null ? "N/A" : String.valueOf(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime));

        String transactionRef = errorResponse.transactionRef;
        if (transactionRef == null || !transactionRef.matches("FD[0-9a-fA-F]{18}")) {
            transactionRef = "N/A";
        }

        log.warn("FD request transactionRef={} outcome={} durationMs={}", transactionRef, errorResponse.reasonCode, durationMs);

        return ResponseEntity.status(fdException.getStatus()).body(errorResponse);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(HttpMessageNotReadableException exception, HttpServletRequest request){

        FdException fdException = new FdException(
                FixedDepositConstants.VALIDATION_ERROR,
                FixedDepositConstants.VALIDATION_ERROR_MESSAGE,
                FixedDepositConstants.HARD,
                null,
                HttpStatus.BAD_REQUEST,
                List.of(new FieldErrorResponse("body","Invalid Request Body"))
        );

        return handleFdException(fdException,request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(
            Exception exception,
            HttpServletRequest request) {

        FdException fdException = new FdException(
                FixedDepositConstants.INTERNAL_ERROR,
                FixedDepositConstants.INTERNAL_ERROR_MESSAGE,
                FixedDepositConstants.SOFT,
                null,
                HttpStatus.INTERNAL_SERVER_ERROR
        );

        return handleFdException(fdException, request);
    }
}
