package com.govardhan.fixeddeposit.fakebank.utility;

import com.govardhan.fixeddeposit.fakebank.constants.FakeBankConstants;

public class FakeBankUtility {

    public static boolean isInsufficientFunds(long amount){
        return amount == FakeBankConstants.FAILURE_AMOUNT;
    }

    public static boolean isBankUnavailable(long amount){
        return amount == FakeBankConstants.UNAVAILABLE_AMOUNT;
    }

    public static boolean isSlowResponse(long amount){
        return amount == FakeBankConstants.TIMEOUT_AMOUNT;
    }

    public static String maskAccountNumber(String accountNumber){
        return (accountNumber == null || accountNumber.length() < 4)
                ? null
                : accountNumber.replaceAll("\\d(?=\\d{4})", "X");
    }


}
