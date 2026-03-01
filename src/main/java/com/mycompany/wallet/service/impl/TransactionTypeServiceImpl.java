package com.mycompany.wallet.service.impl;

import com.mycompany.wallet.domain.TransactionType;
import com.mycompany.wallet.repository.TransactionTypeRepository;
import com.mycompany.wallet.service.TransactionTypeService;
import com.mycompany.wallet.service.dto.TransactionTypeDTO;
import com.mycompany.wallet.service.mapper.TransactionTypeMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.wallet.domain.TransactionType}.
 */
@Service
@Transactional
public class TransactionTypeServiceImpl implements TransactionTypeService {

    private static final Logger LOG = LoggerFactory.getLogger(TransactionTypeServiceImpl.class);

    private final TransactionTypeRepository transactionTypeRepository;

    private final TransactionTypeMapper transactionTypeMapper;

    public TransactionTypeServiceImpl(TransactionTypeRepository transactionTypeRepository, TransactionTypeMapper transactionTypeMapper) {
        this.transactionTypeRepository = transactionTypeRepository;
        this.transactionTypeMapper = transactionTypeMapper;
    }

    @Override
    public TransactionTypeDTO save(TransactionTypeDTO transactionTypeDTO) {
        LOG.debug("Request to save TransactionType : {}", transactionTypeDTO);
        TransactionType transactionType = transactionTypeMapper.toEntity(transactionTypeDTO);
        transactionType = transactionTypeRepository.save(transactionType);
        return transactionTypeMapper.toDto(transactionType);
    }

    @Override
    public TransactionTypeDTO update(TransactionTypeDTO transactionTypeDTO) {
        LOG.debug("Request to update TransactionType : {}", transactionTypeDTO);
        TransactionType transactionType = transactionTypeMapper.toEntity(transactionTypeDTO);
        transactionType = transactionTypeRepository.save(transactionType);
        return transactionTypeMapper.toDto(transactionType);
    }

    @Override
    public Optional<TransactionTypeDTO> partialUpdate(TransactionTypeDTO transactionTypeDTO) {
        LOG.debug("Request to partially update TransactionType : {}", transactionTypeDTO);

        return transactionTypeRepository
            .findById(transactionTypeDTO.getId())
            .map(existingTransactionType -> {
                transactionTypeMapper.partialUpdate(existingTransactionType, transactionTypeDTO);

                return existingTransactionType;
            })
            .map(transactionTypeRepository::save)
            .map(transactionTypeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionTypeDTO> findAll() {
        LOG.debug("Request to get all TransactionTypes");
        return transactionTypeRepository
            .findAll()
            .stream()
            .map(transactionTypeMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TransactionTypeDTO> findOne(Long id) {
        LOG.debug("Request to get TransactionType : {}", id);
        return transactionTypeRepository.findById(id).map(transactionTypeMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete TransactionType : {}", id);
        transactionTypeRepository.deleteById(id);
    }
}
