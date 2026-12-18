package com.govardhan.fixeddeposit.controller;

import com.govardhan.fixeddeposit.constants.FixedDepositConstants;
import com.govardhan.fixeddeposit.dto.FdRequest;
import com.govardhan.fixeddeposit.dto.FdResponse;
import com.govardhan.fixeddeposit.service.FixedDepositService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class FixedDepositController {
    private final FixedDepositService fixedDepositService;

    public FixedDepositController(FixedDepositService fixedDepositService) {
        this.fixedDepositService = fixedDepositService;
    }

    @PostMapping("v1/deposits")
    public ResponseEntity<FdResponse> createFd(@RequestHeader(value = "X-Client-Id", required = false)String clientId,
                                               @RequestHeader(value = "Idempotency-Key", required = false)String idempotencyKey,
                                               @RequestBody FdRequest request){
        FdResponse response = fixedDepositService.createFd(clientId,idempotencyKey,request);

        if (FixedDepositConstants.PENDING.equals(response.status)){
            return ResponseEntity.accepted().body(response);
        }
        return ResponseEntity.ok(response);

    }

    @GetMapping("v1/transaction/{transactionRef}")
    public ResponseEntity<FdResponse> getTransaction(@PathVariable("transactionRef")String transactionRef){

        FdResponse response = fixedDepositService.getTransaction(transactionRef);
        return response !=null ? ResponseEntity.ok(response) : ResponseEntity.notFound().build();
    }

}
