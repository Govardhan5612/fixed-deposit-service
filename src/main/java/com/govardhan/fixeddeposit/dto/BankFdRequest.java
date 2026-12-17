package com.govardhan.fixeddeposit.dto;

public class BankFdRequest {

    public String transactionRef;
    public String customerRef;
    public String sourceAccount;
    public long amount;
    public int tenureMonths;

}
