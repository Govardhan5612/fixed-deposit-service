package com.govardhan.fixeddeposit.service;

import com.govardhan.fixeddeposit.connector.BankConnector;
import com.govardhan.fixeddeposit.dto.BankFdRequest;
import com.govardhan.fixeddeposit.dto.BankFdResponse;
import com.govardhan.fixeddeposit.dto.FdRequest;
import com.govardhan.fixeddeposit.dto.FdResponse;
import com.govardhan.fixeddeposit.utility.TransactionReferenceUtility;
import org.springframework.stereotype.Service;

@Service
public class FixedDepositService {
    private final BankConnector bankConnector;


    public FixedDepositService(BankConnector bankConnector) {
        this.bankConnector = bankConnector;
    }

    public FdResponse createFd(String clientId, String idempotencyKey, FdRequest request){
        String transactionRef = TransactionReferenceUtility.generateTransactionRef(clientId,idempotencyKey);

        BankFdResponse bankResponse = bankConnector.getTransaction(transactionRef);
        if (bankResponse == null){
            BankFdRequest bankFdRequest = createRequest(request,transactionRef);
             bankResponse = bankConnector.createFd(bankFdRequest);

        }
        return mapResponse(bankResponse);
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

    public FdResponse getTransaction(String transactionRef){
        BankFdResponse response = bankConnector.getTransaction(transactionRef);
        return response != null ? mapResponse(response) : null;
    }
}
