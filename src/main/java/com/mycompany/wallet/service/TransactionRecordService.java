package com.mycompany.wallet.service;

import com.mycompany.wallet.service.dto.TransactionRecordDTO;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service Interface for managing {@link com.mycompany.wallet.domain.TransactionRecord}.
 */
public interface TransactionRecordService {
    /**
     * Save a transactionRecord.
     *
     * @param transactionRecordDTO the entity to save.
     * @return the persisted entity.
     */
    TransactionRecordDTO save(TransactionRecordDTO transactionRecordDTO);

    /**
     * Updates a transactionRecord.
     *
     * @param transactionRecordDTO the entity to update.
     * @return the persisted entity.
     */
    TransactionRecordDTO update(TransactionRecordDTO transactionRecordDTO);

    /**
     * Partially updates a transactionRecord.
     *
     * @param transactionRecordDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<TransactionRecordDTO> partialUpdate(TransactionRecordDTO transactionRecordDTO);

    /**
     * Get all the transactionRecords with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<TransactionRecordDTO> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Get the "id" transactionRecord.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<TransactionRecordDTO> findOne(Long id);

    /**
     * Delete the "id" transactionRecord.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
