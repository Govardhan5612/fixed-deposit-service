package com.govardhan.fixeddeposit.fakebank.exception;

import com.govardhan.fixeddeposit.fakebank.constants.FakeBankConstants;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class FakeBankExceptionHandler {


    @ExceptionHandler
    public ResponseEntity<Map<String,String>> handleFakeBankException(FakeBankException fakeBankException){
        HttpStatus status = switch (fakeBankException.getCode()){
            case FakeBankConstants.NOT_FOUND -> HttpStatus.NOT_FOUND;
            case FakeBankConstants.DUPLICATE_TRANSACTION -> HttpStatus.CONFLICT;
            case FakeBankConstants.BANK_UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;

            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
        return ResponseEntity.status(status).body(Map.of("reason", fakeBankException.getCode()));
    }

}
