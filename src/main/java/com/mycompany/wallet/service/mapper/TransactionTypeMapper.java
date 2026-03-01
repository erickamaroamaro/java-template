package com.mycompany.wallet.service.mapper;

import com.mycompany.wallet.domain.TransactionType;
import com.mycompany.wallet.service.dto.TransactionTypeDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link TransactionType} and its DTO {@link TransactionTypeDTO}.
 */
@Mapper(componentModel = "spring")
public interface TransactionTypeMapper extends EntityMapper<TransactionTypeDTO, TransactionType> {}
