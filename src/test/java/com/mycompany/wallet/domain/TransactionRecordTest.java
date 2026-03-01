package com.mycompany.wallet.domain;

import static com.mycompany.wallet.domain.TransactionRecordTestSamples.*;
import static com.mycompany.wallet.domain.TransactionTypeTestSamples.*;
import static com.mycompany.wallet.domain.WalletTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.wallet.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class TransactionRecordTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(TransactionRecord.class);
        TransactionRecord transactionRecord1 = getTransactionRecordSample1();
        TransactionRecord transactionRecord2 = new TransactionRecord();
        assertThat(transactionRecord1).isNotEqualTo(transactionRecord2);

        transactionRecord2.setId(transactionRecord1.getId());
        assertThat(transactionRecord1).isEqualTo(transactionRecord2);

        transactionRecord2 = getTransactionRecordSample2();
        assertThat(transactionRecord1).isNotEqualTo(transactionRecord2);
    }

    @Test
    void walletTest() {
        TransactionRecord transactionRecord = getTransactionRecordRandomSampleGenerator();
        Wallet walletBack = getWalletRandomSampleGenerator();

        transactionRecord.setWallet(walletBack);
        assertThat(transactionRecord.getWallet()).isEqualTo(walletBack);

        transactionRecord.wallet(null);
        assertThat(transactionRecord.getWallet()).isNull();
    }

    @Test
    void typeTest() {
        TransactionRecord transactionRecord = getTransactionRecordRandomSampleGenerator();
        TransactionType transactionTypeBack = getTransactionTypeRandomSampleGenerator();

        transactionRecord.setType(transactionTypeBack);
        assertThat(transactionRecord.getType()).isEqualTo(transactionTypeBack);

        transactionRecord.type(null);
        assertThat(transactionRecord.getType()).isNull();
    }
}
