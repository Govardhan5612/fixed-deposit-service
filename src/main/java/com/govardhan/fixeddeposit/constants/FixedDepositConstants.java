package com.govardhan.fixeddeposit.constants;

public class FixedDepositConstants {

    // Status codes
    public static final String SUCCESS = "SUCCESS";
    public static final String FAILED = "FAILED";
    public static final String PENDING = "PENDING";


    //Error codes
    public static final String BANK_UNAVAILABLE = "BANK_UNAVAILABLE";
    public static final String NOT_FOUND = "NOT_FOUND";
    public static final String VALIDATION_ERROR = "VALIDATION_ERROR";
    public static final String INTERNAL_ERROR = "INTERNAL_ERROR";


    //Reject codes
    public static final String SOFT = "SOFT";
    public static final String HARD = "HARD";

    //Error messages
    public static final String BANK_UNAVAILABLE_MESSAGE = "Bank system is unavailable";
    public static final String NOT_FOUND_MESSAGE = "Transaction not found";
    public static final String VALIDATION_ERROR_MESSAGE = "Request validation failed";
    public static final String INTERNAL_ERROR_MESSAGE = "An unexpected error occurred";
}
