package com.govardhan.fixeddeposit;

import com.govardhan.fixeddeposit.dto.ErrorResponse;
import com.govardhan.fixeddeposit.dto.FdRequest;
import com.govardhan.fixeddeposit.dto.FdResponse;
import com.govardhan.fixeddeposit.fakebank.dto.FakeBankFdRequest;
import com.govardhan.fixeddeposit.fakebank.service.FakeBankService;
import com.govardhan.fixeddeposit.utility.TransactionReferenceUtility;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.web.client.RestClient;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.math.BigDecimal;
import java.util.UUID;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
        properties = "server.port=5613"
)
@ExtendWith(OutputCaptureExtension.class)
@Execution(ExecutionMode.SAME_THREAD)
class FixedDepositServiceApplicationTests {
    private static final String CLIENT_ID = "unisure";
    private static final String CUSTOMER_REF = "CUST-1001";
    private static final String SOURCE_ACCOUNT = "501234567890";
    private static final String MASKED_ACCOUNT = "XXXXXXXX7890";

    private final CircuitBreaker bankCircuitBreaker;
    private final RestClient restClient;

    @Autowired
    FixedDepositServiceApplicationTests(
            @Qualifier("bankCircuitBreaker") CircuitBreaker bankCircuitBreaker) {
        this.bankCircuitBreaker = bankCircuitBreaker;
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:5613")
                .build();
    }

    @MockitoSpyBean
    private FakeBankService fakeBankService;

    @BeforeEach
    void setUp() {
        bankCircuitBreaker.reset();
        clearInvocations(fakeBankService);
    }

    //test 01 : Successful FD creation
    @Test
    void shouldCreateFdSuccessfully(){
        FdResponse response = assertResponse(200, createFd(uniqueKey(), 25000, 12, FdResponse.class));
        assertEquals("SUCCESS", response.status);
        assertNotNull(response.fdAccountNumber);
        assertEquals(MASKED_ACCOUNT, response.maskedSourceAccount);
    }

    // test 2: Same request with same idempotency key
    @Test
    void shouldReturnSameDepositForSameIdempotencyKey() {
        String key = uniqueKey();
        FdResponse firstResponse = assertResponse(200, createFd(key, 25000, 12, FdResponse.class));
        FdResponse secondResponse = assertResponse(200, createFd(key, 25000, 12, FdResponse.class));

        assertEquals("SUCCESS", firstResponse.status);
        assertEquals("SUCCESS", secondResponse.status);

        assertEquals(firstResponse.transactionRef, secondResponse.transactionRef);
        assertEquals(firstResponse.fdAccountNumber, secondResponse.fdAccountNumber);
        verify(fakeBankService, times(1)).createDd(any(FakeBankFdRequest.class));
    }

    // test 3: Insufficient funds and retry
    @Test
    void shouldReturnFailedForInsufficientFunds() {
        String key = uniqueKey();

        FdResponse firstResponse = assertResponse(200, createFd(key, 13, 12, FdResponse.class));
        FdResponse secondResponse = assertResponse(200, createFd(key, 13, 12, FdResponse.class));

        assertEquals("FAILED", firstResponse.status);
        assertEquals("FAILED", secondResponse.status);
        assertEquals("INSUFFICIENT_FUNDS", firstResponse.reasonCode);
        assertEquals(firstResponse.reasonCode, secondResponse.reasonCode);
        assertEquals(firstResponse.transactionRef, secondResponse.transactionRef);
        verify(fakeBankService, times(1)).createDd(any(FakeBankFdRequest.class));
    }

    // test 4: Slow bank response
    @Test
    void shouldReturnPendingWhenBankTimesOut() {
        FdResponse response = assertResponse(202, createFd(uniqueKey(), 999, 12, FdResponse.class));

        assertEquals("PENDING", response.status);
        assertNotNull(response.transactionRef);
        verify(fakeBankService, times(1)).createDd(any(FakeBankFdRequest.class));
    }

    // test 5: Retry after timeout
    @Test
    void shouldReturnSuccessOnRetryAfterTimeout() {
        String key = uniqueKey();
        FdResponse firstResponse = assertResponse(202, createFd(key, 999, 12, FdResponse.class));
        FdResponse secondResponse = assertResponse(200, createFd(key, 999, 12, FdResponse.class));

        assertEquals("PENDING", firstResponse.status);
        assertEquals("SUCCESS", secondResponse.status);
        assertEquals(firstResponse.transactionRef, secondResponse.transactionRef);
        assertNotNull(secondResponse.fdAccountNumber);
        verify(fakeBankService, times(2)).getTransaction(firstResponse.transactionRef);
        verify(fakeBankService, times(1)).createDd(any(FakeBankFdRequest.class));
    }

    // test 6: Bank unavailable
    @Test
    void shouldReturnBankUnavailable() {
        ErrorResponse response = assertResponse(503, createFd(uniqueKey(), 500, 12, ErrorResponse.class));

        assertEquals("BANK_UNAVAILABLE", response.reasonCode);
        assertEquals("SOFT", response.rejectType);
    }

    // test 7: Circuit breaker opens after five failures
    @Test
    void shouldOpenCircuitBreakerAfterFiveFailures() {

        // Step 1: Send five requests that fail at the bank
        for (int i = 0; i < 5; i++) {
            ErrorResponse response = assertResponse(503, createFd(uniqueKey(), 500, 12, ErrorResponse.class));
            assertEquals("BANK_UNAVAILABLE", response.reasonCode);
        }

        // Step 2: Verify circuit breaker is OPEN
        assertEquals(CircuitBreaker.State.OPEN, bankCircuitBreaker.getState());

        // Step 3: Verify bank creation was called five times
        verify(fakeBankService, times(5)).createDd(any(FakeBankFdRequest.class));

        // Step 4: Clear Mockito invocation history
        clearInvocations(fakeBankService);

        // Step 5: Send a normally successful request
        ErrorResponse response = assertResponse(503, createFd(uniqueKey(), 25000, 12, ErrorResponse.class));
        assertEquals("BANK_UNAVAILABLE", response.reasonCode);
        assertEquals("SOFT", response.rejectType);

        // Step 6: Verify that the bank was not called
        verifyNoInteractions(fakeBankService);
    }

    // test 8: Invalid input
    @Test
    void shouldReturnValidationErrorForInvalidTenure() {
        ErrorResponse response = assertResponse(400, createFd(uniqueKey(), 25000, 3, ErrorResponse.class));
        assertEquals("VALIDATION_ERROR", response.reasonCode);
        assertEquals("HARD", response.rejectType);

        assertNotNull(response.errors);
        assertEquals(1, response.errors.size());
        assertEquals("tenureMonths", response.errors.get(0).field);
    }

    // test 9: Missing Idempotency-Key
    @Test
    void shouldReturnBadRequestForMissingIdempotencyKey() {
        ErrorResponse response = assertResponse(400, createFd(null, 25000, 12, ErrorResponse.class));
        assertEquals("VALIDATION_ERROR", response.reasonCode);
    }

    // test 10: Unknown transaction reference
    @Test
    void shouldReturnNotFoundForUnknownTransactionRef() {
        String transactionRef = TransactionReferenceUtility.generateTransactionRef(CLIENT_ID, uniqueKey());
        ResponseEntity<ErrorResponse> response = restClient.get()
                .uri("/v1/transaction/{transactionRef}", transactionRef)
                .retrieve()
                .onStatus(HttpStatusCode::isError,
                        (request, errorResponse) -> {})
                .toEntity(ErrorResponse.class);

        assertResponse(404, response);
    }

    // Scenario 11: No sensitive account details in logs
    @Test
    void shouldNotLogFullAccountNumber(CapturedOutput output) {
        FdResponse response = assertResponse(200, createFd(uniqueKey(), 25000, 12, FdResponse.class));
        String logs = output.getAll();
        assertTrue(logs.contains(response.transactionRef));
        assertTrue(logs.contains("outcome=SUCCESS"));
        assertTrue(logs.contains("durationMs="));
        assertFalse(logs.contains(SOURCE_ACCOUNT));
        assertFalse(logs.contains(CUSTOMER_REF));
        assertEquals(MASKED_ACCOUNT, response.maskedSourceAccount);
    }
    // Common methods for test cases
    private String uniqueKey() {
        return UUID.randomUUID().toString();
    }

    private <T> ResponseEntity<T> createFd(
            String idempotencyKey,
            long amount,
            int tenureMonths,
            Class<T> responseType) {

        FdRequest request = new FdRequest();

        request.customerRef = CUSTOMER_REF;
        request.sourceAccount = SOURCE_ACCOUNT;
        request.amount = BigDecimal.valueOf(amount);
        request.tenureMonths = BigDecimal.valueOf(tenureMonths);

        RestClient.RequestBodySpec requestSpec = restClient.post()
                .uri("/v1/deposits")
                .header("X-Client-Id", CLIENT_ID)
                .contentType(MediaType.APPLICATION_JSON);

        if (idempotencyKey != null) {
            requestSpec.header("Idempotency-Key", idempotencyKey);
        }

        return requestSpec.body(request)
                .retrieve()
                .onStatus(HttpStatusCode::isError,
                        (httpRequest, httpResponse) -> {})
                .toEntity(responseType);
    }

    private <T> T assertResponse(
            int expectedStatus,
            ResponseEntity<T> response) {

        assertEquals(expectedStatus,
                response.getStatusCode().value());

        assertNotNull(response.getBody());

        return response.getBody();
    }



}
