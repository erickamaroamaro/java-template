package com.mycompany.wallet.service;

import com.mycompany.wallet.domain.*; // for static metamodels
import com.mycompany.wallet.domain.TransactionRecord;
import com.mycompany.wallet.repository.TransactionRecordRepository;
import com.mycompany.wallet.service.criteria.TransactionRecordCriteria;
import com.mycompany.wallet.service.dto.TransactionRecordDTO;
import com.mycompany.wallet.service.mapper.TransactionRecordMapper;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link TransactionRecord} entities in the database.
 * The main input is a {@link TransactionRecordCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link TransactionRecordDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class TransactionRecordQueryService extends QueryService<TransactionRecord> {

    private static final Logger LOG = LoggerFactory.getLogger(TransactionRecordQueryService.class);

    private final TransactionRecordRepository transactionRecordRepository;

    private final TransactionRecordMapper transactionRecordMapper;

    public TransactionRecordQueryService(
        TransactionRecordRepository transactionRecordRepository,
        TransactionRecordMapper transactionRecordMapper
    ) {
        this.transactionRecordRepository = transactionRecordRepository;
        this.transactionRecordMapper = transactionRecordMapper;
    }

    /**
     * Return a {@link Page} of {@link TransactionRecordDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<TransactionRecordDTO> findByCriteria(TransactionRecordCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<TransactionRecord> specification = createSpecification(criteria);
        return transactionRecordRepository.findAll(specification, page).map(transactionRecordMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(TransactionRecordCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<TransactionRecord> specification = createSpecification(criteria);
        return transactionRecordRepository.count(specification);
    }

    /**
     * Function to convert {@link TransactionRecordCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<TransactionRecord> createSpecification(TransactionRecordCriteria criteria) {
        Specification<TransactionRecord> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), TransactionRecord_.id),
                buildStringSpecification(criteria.getTransactionId(), TransactionRecord_.transactionId),
                buildRangeSpecification(criteria.getAmount(), TransactionRecord_.amount),
                buildStringSpecification(criteria.getDescription(), TransactionRecord_.description),
                buildSpecification(criteria.getStatus(), TransactionRecord_.status),
                buildRangeSpecification(criteria.getTimestamp(), TransactionRecord_.timestamp),
                buildSpecification(criteria.getWalletId(), root -> root.join(TransactionRecord_.wallet, JoinType.LEFT).get(Wallet_.id)),
                buildSpecification(criteria.getTypeId(), root -> root.join(TransactionRecord_.type, JoinType.LEFT).get(TransactionType_.id))
            );
        }
        return specification;
    }
}
