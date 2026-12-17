package com.govardhan.fixeddeposit.fakebank.exception;

public class FakeBankException extends RuntimeException{
    private final String code;

    public FakeBankException(String code){
        super(code);
        this.code = code;
    }

    public String getCode(){
        return code;
    }
}
