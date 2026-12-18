package com.govardhan.fixeddeposit.controller;

import com.govardhan.fixeddeposit.constants.FixedDepositConstants;
import com.govardhan.fixeddeposit.dto.FdRequest;
import com.govardhan.fixeddeposit.dto.FdResponse;
import com.govardhan.fixeddeposit.service.FixedDepositService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.tomcat.autoconfigure.TomcatServerProperties;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.TimeUnit;

@RestController
public class FixedDepositController {
    private static final Logger log = LoggerFactory.getLogger(FixedDepositController.class);
    private final FixedDepositService fixedDepositService;

    public FixedDepositController(FixedDepositService fixedDepositService) {
        this.fixedDepositService = fixedDepositService;
    }

    @PostMapping("v1/deposits")
    public ResponseEntity<FdResponse> createFd(@RequestHeader(value = "X-Client-Id", required = false)String clientId,
                                               @RequestHeader(value = "Idempotency-Key", required = false)String idempotencyKey,
                                               @RequestBody FdRequest request, HttpServletRequest servletRequest){

        long startTime = System.nanoTime();
        servletRequest.setAttribute("startTime",startTime);
        FdResponse response = fixedDepositService.createFd(clientId,idempotencyKey,request);
        logResponse(response,startTime);

        if (FixedDepositConstants.PENDING.equals(response.status)){
            return ResponseEntity.accepted().body(response);
        }
        return ResponseEntity.ok(response);

    }

    @GetMapping("v1/transaction/{transactionRef}")
    public ResponseEntity<FdResponse> getTransaction(@PathVariable("transactionRef")String transactionRef, HttpServletRequest servletRequest){
        long startTime = System.nanoTime();
        servletRequest.setAttribute("startTime",startTime);

        FdResponse response = fixedDepositService.getTransaction(transactionRef);
        logResponse(response,startTime);
        return ResponseEntity.ok(response);
    }

    private void logResponse(FdResponse response, long statTime){
        long duration = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - statTime);
        String transactionRef = response.transactionRef;

        if (transactionRef == null || !transactionRef.matches("FD[0-9a-fA-F]{18}")){
            transactionRef = "NA";
        }
        log.info("FD request transactionRef={} outcome={} durationMs={}", transactionRef, response.status, duration);
    }

}
