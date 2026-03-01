package com.mycompany.wallet.service.dto;

import com.mycompany.wallet.domain.enumeration.TransactionStatus;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycompany.wallet.domain.TransactionRecord} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TransactionRecordDTO implements Serializable {

    private Long id;

    @NotNull
    private String transactionId;

    @NotNull
    private BigDecimal amount;

    private String description;

    @NotNull
    private TransactionStatus status;

    @NotNull
    private Instant timestamp;

    private WalletDTO wallet;

    private TransactionTypeDTO type;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public WalletDTO getWallet() {
        return wallet;
    }

    public void setWallet(WalletDTO wallet) {
        this.wallet = wallet;
    }

    public TransactionTypeDTO getType() {
        return type;
    }

    public void setType(TransactionTypeDTO type) {
        this.type = type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TransactionRecordDTO)) {
            return false;
        }

        TransactionRecordDTO transactionRecordDTO = (TransactionRecordDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, transactionRecordDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TransactionRecordDTO{" +
            "id=" + getId() +
            ", transactionId='" + getTransactionId() + "'" +
            ", amount=" + getAmount() +
            ", description='" + getDescription() + "'" +
            ", status='" + getStatus() + "'" +
            ", timestamp='" + getTimestamp() + "'" +
            ", wallet=" + getWallet() +
            ", type=" + getType() +
            "}";
    }
}
