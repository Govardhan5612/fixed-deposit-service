package com.govardhan.fixeddeposit.dto;

import java.math.BigDecimal;

public class BankFdRequest {

    public String transactionRef;
    public String customerRef;
    public String sourceAccount;
    public BigDecimal amount;
    public BigDecimal tenureMonths;

}
