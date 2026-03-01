package com.mycompany.wallet.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class TransactionRecordTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static TransactionRecord getTransactionRecordSample1() {
        return new TransactionRecord().id(1L).transactionId("transactionId1").description("description1");
    }

    public static TransactionRecord getTransactionRecordSample2() {
        return new TransactionRecord().id(2L).transactionId("transactionId2").description("description2");
    }

    public static TransactionRecord getTransactionRecordRandomSampleGenerator() {
        return new TransactionRecord()
            .id(longCount.incrementAndGet())
            .transactionId(UUID.randomUUID().toString())
            .description(UUID.randomUUID().toString());
    }
}
