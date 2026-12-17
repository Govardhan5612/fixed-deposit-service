package com.govardhan.fixeddeposit.fakebank.controller;

import com.govardhan.fixeddeposit.fakebank.dto.FakeBankFdRequest;
import com.govardhan.fixeddeposit.fakebank.dto.FakeBankFdResponse;
import com.govardhan.fixeddeposit.fakebank.service.FakeBankService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/fake-bank")
public class FakeBankController {

    private final FakeBankService fakeBankService;

    public FakeBankController(FakeBankService fakeBankService){
        this.fakeBankService = fakeBankService;
    }

    @PostMapping("/fd")
    public ResponseEntity<FakeBankFdResponse> createFd(@RequestBody FakeBankFdRequest fakeBankFdRequest){
        return ResponseEntity.ok(fakeBankService.createDd(fakeBankFdRequest));
    }

    @GetMapping("/transactions/{transactionRef}")
    public ResponseEntity<FakeBankFdResponse> getTransaction(@PathVariable String transactionRef) {

        return ResponseEntity.ok(
                fakeBankService.getTransaction(transactionRef));
    }

}
