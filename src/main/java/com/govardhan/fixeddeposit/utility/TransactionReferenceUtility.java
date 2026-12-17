package com.govardhan.fixeddeposit.utility;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class TransactionReferenceUtility {
    private static final String FD_PREFIX = "FD";
    private static final int UUID_LENGTH = 18;
    public static String generateTransactionRef(String clientId, String idempotencyKey){
        String input = clientId +":"+idempotencyKey;
        String uuid = UUID.nameUUIDFromBytes(input.getBytes(StandardCharsets.UTF_8))
                .toString().replace("-","");
        return FD_PREFIX +  uuid.substring(0,UUID_LENGTH);

    }
}
