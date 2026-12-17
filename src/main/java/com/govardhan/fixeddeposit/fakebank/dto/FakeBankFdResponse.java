package com.govardhan.fixeddeposit.fakebank.dto;

public class FakeBankFdResponse {

    public String transactionRef;
    public String status;
    public String fdAccountNumber;
    public String reason;
    public String maskedSourceAccount;

    public FakeBankFdResponse(String transactionRef, String status, String fdAccountNumber, String reason, String maskedSourceAccount) {
        this.transactionRef = transactionRef;
        this.status = status;
        this.fdAccountNumber = fdAccountNumber;
        this.reason = reason;
        this.maskedSourceAccount = maskedSourceAccount;
    }

    public FakeBankFdResponse(){}

}
