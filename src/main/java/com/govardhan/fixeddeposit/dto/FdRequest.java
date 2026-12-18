package com.govardhan.fixeddeposit.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class FdRequest {
    @NotBlank(message = "Customer reference is required")
    public String customerRef;

    @NotBlank(message = "Source account is required")
    @Pattern(regexp = "[0-9]{9,18}", message = "Source account must contain 9 to 18 digits")
    public String sourceAccount;

    @NotNull(message = "Amount is required")
    @Digits(integer = 19, fraction = 0, message = "Amount must be a whole number")
    public BigDecimal amount;

    @NotNull(message = "Tenure is required")
    @Min(value = 6, message = "Minimum tenure is 6 months")
    @Max(value = 60, message = "Maximum tenure is 60 months")
    @Digits(integer = 2, fraction = 0, message = "Tenure must be a whole number")
    public BigDecimal  tenureMonths;

}
