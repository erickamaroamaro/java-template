package com.mycompany.wallet.service.mapper;

import com.mycompany.wallet.domain.TransactionRecord;
import com.mycompany.wallet.domain.TransactionType;
import com.mycompany.wallet.domain.Wallet;
import com.mycompany.wallet.service.dto.TransactionRecordDTO;
import com.mycompany.wallet.service.dto.TransactionTypeDTO;
import com.mycompany.wallet.service.dto.WalletDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link TransactionRecord} and its DTO {@link TransactionRecordDTO}.
 */
@Mapper(componentModel = "spring")
public interface TransactionRecordMapper extends EntityMapper<TransactionRecordDTO, TransactionRecord> {
    @Mapping(target = "wallet", source = "wallet", qualifiedByName = "walletAccountNumber")
    @Mapping(target = "type", source = "type", qualifiedByName = "transactionTypeName")
    TransactionRecordDTO toDto(TransactionRecord s);

    @Named("walletAccountNumber")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "accountNumber", source = "accountNumber")
    WalletDTO toDtoWalletAccountNumber(Wallet wallet);

    @Named("transactionTypeName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    TransactionTypeDTO toDtoTransactionTypeName(TransactionType transactionType);
}
