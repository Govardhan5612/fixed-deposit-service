package com.govardhan.fixeddeposit.connector;

import com.govardhan.fixeddeposit.dto.BankFdRequest;
import com.govardhan.fixeddeposit.dto.BankFdResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
public class BankConnector {

    private final RestClient fakeBankClient;


    public BankConnector(@Qualifier("fakeBankClient") RestClient fakeBankClient) {
        this.fakeBankClient = fakeBankClient;
    }

    public BankFdResponse createFd(BankFdRequest request){
        return fakeBankClient.post()
                .uri("/fake-bank/fd")
                .body(request)
                .retrieve().body(BankFdResponse.class);
    }

    public BankFdResponse getTransaction(String transactionRef){
        try {
            return fakeBankClient.get()
                    .uri("/fake-bank/transactions/{transactionRef}",transactionRef)
                    .retrieve().body(BankFdResponse.class);
        } catch (HttpClientErrorException exception){
            return null;
        }
    }
}
