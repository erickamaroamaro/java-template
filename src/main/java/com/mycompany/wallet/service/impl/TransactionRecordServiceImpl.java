package com.mycompany.wallet.service.impl;

import com.mycompany.wallet.domain.TransactionRecord;
import com.mycompany.wallet.repository.TransactionRecordRepository;
import com.mycompany.wallet.service.TransactionRecordService;
import com.mycompany.wallet.service.dto.TransactionRecordDTO;
import com.mycompany.wallet.service.mapper.TransactionRecordMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.wallet.domain.TransactionRecord}.
 */
@Service
@Transactional
public class TransactionRecordServiceImpl implements TransactionRecordService {

    private static final Logger LOG = LoggerFactory.getLogger(TransactionRecordServiceImpl.class);

    private final TransactionRecordRepository transactionRecordRepository;

    private final TransactionRecordMapper transactionRecordMapper;

    public TransactionRecordServiceImpl(
        TransactionRecordRepository transactionRecordRepository,
        TransactionRecordMapper transactionRecordMapper
    ) {
        this.transactionRecordRepository = transactionRecordRepository;
        this.transactionRecordMapper = transactionRecordMapper;
    }

    @Override
    public TransactionRecordDTO save(TransactionRecordDTO transactionRecordDTO) {
        LOG.debug("Request to save TransactionRecord : {}", transactionRecordDTO);
        TransactionRecord transactionRecord = transactionRecordMapper.toEntity(transactionRecordDTO);
        transactionRecord = transactionRecordRepository.save(transactionRecord);
        return transactionRecordMapper.toDto(transactionRecord);
    }

    @Override
    public TransactionRecordDTO update(TransactionRecordDTO transactionRecordDTO) {
        LOG.debug("Request to update TransactionRecord : {}", transactionRecordDTO);
        TransactionRecord transactionRecord = transactionRecordMapper.toEntity(transactionRecordDTO);
        transactionRecord = transactionRecordRepository.save(transactionRecord);
        return transactionRecordMapper.toDto(transactionRecord);
    }

    @Override
    public Optional<TransactionRecordDTO> partialUpdate(TransactionRecordDTO transactionRecordDTO) {
        LOG.debug("Request to partially update TransactionRecord : {}", transactionRecordDTO);

        return transactionRecordRepository
            .findById(transactionRecordDTO.getId())
            .map(existingTransactionRecord -> {
                transactionRecordMapper.partialUpdate(existingTransactionRecord, transactionRecordDTO);

                return existingTransactionRecord;
            })
            .map(transactionRecordRepository::save)
            .map(transactionRecordMapper::toDto);
    }

    public Page<TransactionRecordDTO> findAllWithEagerRelationships(Pageable pageable) {
        return transactionRecordRepository.findAllWithEagerRelationships(pageable).map(transactionRecordMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TransactionRecordDTO> findOne(Long id) {
        LOG.debug("Request to get TransactionRecord : {}", id);
        return transactionRecordRepository.findOneWithEagerRelationships(id).map(transactionRecordMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete TransactionRecord : {}", id);
        transactionRecordRepository.deleteById(id);
    }
}
