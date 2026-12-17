package com.govardhan.fixeddeposit.fakebank.constants;

public class FakeBankConstants {

    // Payment status
    public static final String SUCCESS = "SUCCESS";
    public static final String FAILED = "FAILED";

    // Error codes
    public static final String DUPLICATE_TRANSACTION = "DUPLICATE_TRANSACTION";
    public static final String INSUFFICIENT_FUNDS = "INSUFFICIENT_FUNDS";
    public static final String BANK_UNAVAILABLE = "BANK_UNAVAILABLE";
    public static final String NOT_FOUND = "NOT_FOUND";

    // Test cases amounts
    public static final long FAILURE_AMOUNT = 13L;
    public static final long UNAVAILABLE_AMOUNT = 500L;
    public static final long TIMEOUT_AMOUNT = 999L;

    // Test cases configurations
    public static final long RESPONSE_DELAY_MS = 5000L;
    public static final long INITIAL_ACCOUNT_SEQUENCE = 9000000000L;
    public static final String FD_PREFIX = "FD";

}
