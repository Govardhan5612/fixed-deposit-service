package com.govardhan.fixeddeposit.connector;

import com.govardhan.fixeddeposit.config.BankCircuitBreakerConfig;
import com.govardhan.fixeddeposit.dto.BankFdRequest;
import com.govardhan.fixeddeposit.dto.BankFdResponse;
import com.govardhan.fixeddeposit.dto.FdResponse;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.SocketException;
import java.net.SocketTimeoutException;

@Component
public class BankConnector {

    private final RestClient fakeBankClient;
    private final CircuitBreaker bankCircuitBreakerConfig;


    public BankConnector(@Qualifier("fakeBankClient") RestClient fakeBankClient, @Qualifier("bankCircuitBreaker") CircuitBreaker bankCircuitBreakerConfig) {
        this.fakeBankClient = fakeBankClient;
        this.bankCircuitBreakerConfig = bankCircuitBreakerConfig;
    }

    public BankFdResponse createFd(BankFdRequest request){
        return bankCircuitBreakerConfig.executeSupplier(() -> {
            BankFdResponse response = fakeBankClient.post()
                    .uri("/fake-bank/fd")
                    .body(request)
                    .retrieve()
                    .body(BankFdResponse.class);
            return requireBody(response);
        });
    }

    private BankFdResponse requireBody(BankFdResponse response){
        if (response == null){
            throw new RestClientException("Empty response from fake bank");
        }
        return response;
    }

    public BankFdResponse getTransaction(String transactionRef){
        try {
            return bankCircuitBreakerConfig.executeSupplier(() ->{
                BankFdResponse response = fakeBankClient.get()
                        .uri("/fake-bank/transactions/{transactionRef}",transactionRef)
                        .retrieve()
                        .body(BankFdResponse.class);
                return requireBody(response);
            });
        } catch (HttpClientErrorException.NotFound exception){
            return null;
        }
    }

    public static boolean isTimeout(Throwable exception){
        while (exception != null){
            if (exception instanceof SocketTimeoutException){
                return true;
            }
            exception = exception.getCause();
        }
        return false;
    }


}
