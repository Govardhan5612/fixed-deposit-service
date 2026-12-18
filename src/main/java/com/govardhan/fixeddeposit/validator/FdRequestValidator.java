package com.govardhan.fixeddeposit.validator;

import com.govardhan.fixeddeposit.constants.FixedDepositConstants;
import com.govardhan.fixeddeposit.dto.FdRequest;
import com.govardhan.fixeddeposit.dto.FieldErrorResponse;
import com.govardhan.fixeddeposit.exception.FdException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class FdRequestValidator {
    private final Validator validator;
    private final BigDecimal minimumAmount;

    public FdRequestValidator(Validator validator, @Value("${fixed-deposit.minimum-amount}") BigDecimal minimumAmount) {
        this.validator = validator;
        this.minimumAmount = minimumAmount;
    }

    public void validate(String clientId, String idempotencyKey, FdRequest request) {

        Map<String, String> fieldErrors = new LinkedHashMap<>();

        if (clientId == null || clientId.isBlank()) {
            fieldErrors.put("X-Client-Id", "X-Client-Id is required");
        }

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            fieldErrors.put("Idempotency-Key", "Idempotency-Key is required");
        }

        if (request == null) {
            fieldErrors.put("body", "Request body is required");

        } else {
            Set<ConstraintViolation<FdRequest>> violations = validator.validate(request);

            for (ConstraintViolation<FdRequest> violation : violations) {
                String field = violation.getPropertyPath().toString();
                fieldErrors.putIfAbsent(field, violation.getMessage());
            }

            if (request.amount != null && request.amount.compareTo(minimumAmount) < 0) {
                fieldErrors.putIfAbsent("amount", "Minimum amount must be " + minimumAmount);
            }
        }

        if (!fieldErrors.isEmpty()) {

            List<FieldErrorResponse> errors = fieldErrors.entrySet()
                    .stream()
                    .map(entry -> new FieldErrorResponse(
                            entry.getKey(),
                            entry.getValue()
                    ))
                    .toList();

            throw new FdException(
                    FixedDepositConstants.VALIDATION_ERROR,
                    FixedDepositConstants.VALIDATION_ERROR_MESSAGE,
                    FixedDepositConstants.HARD,
                    null,
                    HttpStatus.BAD_REQUEST,
                    errors
            );
        }
    }
}
