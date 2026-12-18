package com.govardhan.fixeddeposit.service;

import com.govardhan.fixeddeposit.connector.BankConnector;
import com.govardhan.fixeddeposit.constants.FixedDepositConstants;
import com.govardhan.fixeddeposit.dto.BankFdRequest;
import com.govardhan.fixeddeposit.dto.BankFdResponse;
import com.govardhan.fixeddeposit.dto.FdRequest;
import com.govardhan.fixeddeposit.dto.FdResponse;
import com.govardhan.fixeddeposit.exception.FdException;
import com.govardhan.fixeddeposit.utility.TransactionReferenceUtility;
import com.govardhan.fixeddeposit.validator.FdRequestValidator;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

@Service
public class FixedDepositService {
    private final FdRequestValidator fdRequestValidator;
    private final BankConnector bankConnector;


    public FixedDepositService(BankConnector bankConnector, FdRequestValidator fdRequestValidator) {
        this.bankConnector = bankConnector;
        this.fdRequestValidator = fdRequestValidator;
    }

    public FdResponse createFd(String clientId, String idempotencyKey, FdRequest request){
        fdRequestValidator.validate(clientId,idempotencyKey,request);
        String transactionRef = TransactionReferenceUtility.generateTransactionRef(clientId,idempotencyKey);

        try {
            BankFdResponse bankResponse = bankConnector.getTransaction(transactionRef);
            if (bankResponse != null) {
                return mapResponse(bankResponse);
            }
            return createBankFd(request, transactionRef);

        } catch (CallNotPermittedException exception){
            throw bankUnavailable(transactionRef);
        } catch (RestClientException exception){
            if (BankConnector.isTimeout(exception)){
                return pendingResponse(transactionRef, request.sourceAccount);
            }
            throw bankUnavailable(transactionRef);
        }


    }

    private FdResponse createBankFd(FdRequest request, String transactionRef){
        try {
            BankFdResponse bankFdResponse = bankConnector.createFd(createRequest(request, transactionRef));
            return mapResponse((bankFdResponse));
        } catch (HttpClientErrorException.Conflict exception){
            BankFdResponse bankFdResponse = bankConnector.getTransaction(transactionRef);
            return bankFdResponse != null ? mapResponse(bankFdResponse) : pendingResponse(transactionRef, request.sourceAccount);
        }

    }

    private FdResponse pendingResponse(String transactionRef, String sourceAccount){
        FdResponse fdResponse = new FdResponse();
        fdResponse.transactionRef = transactionRef;
        fdResponse.status = FixedDepositConstants.PENDING;
        fdResponse.maskedSourceAccount = sourceAccount == null ? null : sourceAccount.replaceAll("\\d(?=\\d{4})", "X");

        return fdResponse;
    }

    private FdException bankUnavailable(String transactionRef) {

        return new FdException(
                FixedDepositConstants.BANK_UNAVAILABLE,
                FixedDepositConstants.BANK_UNAVAILABLE_MESSAGE,
                FixedDepositConstants.SOFT,
                transactionRef,
                HttpStatus.SERVICE_UNAVAILABLE
        );

    }


        private BankFdRequest createRequest(FdRequest request, String transactionRef){
        BankFdRequest bankRequest = new BankFdRequest();

        bankRequest.transactionRef = transactionRef;
        bankRequest.customerRef = request.customerRef;
        bankRequest.sourceAccount = request.sourceAccount;
        bankRequest.amount = request.amount;
        bankRequest.tenureMonths = request.tenureMonths;
        return bankRequest;
    }

    private FdResponse mapResponse(BankFdResponse bankResponse) {
        FdResponse response = new FdResponse();

        response.transactionRef = bankResponse.transactionRef;
        response.status = bankResponse.status;
        response.fdAccountNumber = bankResponse.fdAccountNumber;
        response.reasonCode = bankResponse.reason;
        response.maskedSourceAccount = bankResponse.maskedSourceAccount;
        return response;
    }

    public FdResponse getTransaction(String transactionRef) {
        try {
            BankFdResponse response = bankConnector.getTransaction(transactionRef);
            if (response == null) {
                throw new FdException(
                        FixedDepositConstants.NOT_FOUND,
                        FixedDepositConstants.NOT_FOUND_MESSAGE,
                        FixedDepositConstants.HARD,
                        transactionRef,
                        HttpStatus.NOT_FOUND
                );
            }
            return mapResponse(response);
        } catch (CallNotPermittedException | RestClientException exception){
            throw bankUnavailable(transactionRef);
        }
    }
}
