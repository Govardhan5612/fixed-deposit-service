package com.govardhan.fixeddeposit.fakebank.service;
import com.govardhan.fixeddeposit.fakebank.constants.FakeBankConstants;
import com.govardhan.fixeddeposit.fakebank.dto.FakeBankFdRequest;
import com.govardhan.fixeddeposit.fakebank.dto.FakeBankFdResponse;
import com.govardhan.fixeddeposit.fakebank.exception.FakeBankException;
import com.govardhan.fixeddeposit.fakebank.utility.FakeBankUtility;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class FakeBankService {

    private final Map<String, FakeBankFdResponse> transactions = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(FakeBankConstants.INITIAL_ACCOUNT_SEQUENCE);

    private static final Logger log =
            LoggerFactory.getLogger(FakeBankService.class);

    public FakeBankFdResponse createDd(FakeBankFdRequest request){
        FakeBankFdResponse response = transactions.compute(
                request.transactionRef,
                (transactionsReference, existingTransactionReference) -> {
                    if (existingTransactionReference != null){
                        log.warn("transactionsReference={} outcome={}",
                                transactionsReference,
                                FakeBankConstants.DUPLICATE_TRANSACTION);
                        throw new FakeBankException(FakeBankConstants.DUPLICATE_TRANSACTION);
                    }
                    if (FakeBankUtility.isBankUnavailable(request.amount)){
                        log.warn("transactionRef={} outcome={}",
                                request.transactionRef,
                                FakeBankConstants.BANK_UNAVAILABLE);
                        throw new FakeBankException(FakeBankConstants.BANK_UNAVAILABLE);
                    }

                    String maskedAccountNumber = FakeBankUtility.maskAccountNumber(request.sourceAccount);
                    if (FakeBankUtility.isInsufficientFunds(request.amount)){
                        return new FakeBankFdResponse(
                                transactionsReference,
                                FakeBankConstants.FAILED,
                                null,
                                FakeBankConstants.INSUFFICIENT_FUNDS,
                                maskedAccountNumber
                        );
                    }

                    return new FakeBankFdResponse(
                            transactionsReference,
                            FakeBankConstants.SUCCESS,
                            FakeBankConstants.FD_PREFIX + sequence.incrementAndGet(),
                            null,
                            maskedAccountNumber
                    );
                }
        );
        if (FakeBankUtility.isSlowResponse(request.amount)){
            delay();
        }
        return response;
    }

    public void delay(){
        try{
            Thread.sleep(FakeBankConstants.RESPONSE_DELAY_MS);
        } catch (InterruptedException exception){
            Thread.currentThread().interrupt();
            throw new FakeBankException(FakeBankConstants.BANK_UNAVAILABLE);
        }
    }

    public FakeBankFdResponse getTransaction(String transactionRef){
        FakeBankFdResponse response = transactions.get(transactionRef);
        if (response == null) {
            log.info("transactionRef={} outcome={}",
                    transactionRef,
                    FakeBankConstants.NOT_FOUND);
            throw new FakeBankException(FakeBankConstants.NOT_FOUND);
        }
        return response;
    }




}
