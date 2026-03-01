package com.mycompany.wallet.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class WalletTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static Wallet getWalletSample1() {
        return new Wallet().id(1L).accountNumber("accountNumber1").currency("currency1");
    }

    public static Wallet getWalletSample2() {
        return new Wallet().id(2L).accountNumber("accountNumber2").currency("currency2");
    }

    public static Wallet getWalletRandomSampleGenerator() {
        return new Wallet()
            .id(longCount.incrementAndGet())
            .accountNumber(UUID.randomUUID().toString())
            .currency(UUID.randomUUID().toString());
    }
}
