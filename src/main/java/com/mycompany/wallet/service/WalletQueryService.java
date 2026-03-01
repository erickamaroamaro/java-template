package com.mycompany.wallet.service;

import com.mycompany.wallet.domain.*; // for static metamodels
import com.mycompany.wallet.domain.Wallet;
import com.mycompany.wallet.repository.WalletRepository;
import com.mycompany.wallet.service.criteria.WalletCriteria;
import com.mycompany.wallet.service.dto.WalletDTO;
import com.mycompany.wallet.service.mapper.WalletMapper;
import jakarta.persistence.criteria.JoinType;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Wallet} entities in the database.
 * The main input is a {@link WalletCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link WalletDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class WalletQueryService extends QueryService<Wallet> {

    private static final Logger LOG = LoggerFactory.getLogger(WalletQueryService.class);

    private final WalletRepository walletRepository;

    private final WalletMapper walletMapper;

    public WalletQueryService(WalletRepository walletRepository, WalletMapper walletMapper) {
        this.walletRepository = walletRepository;
        this.walletMapper = walletMapper;
    }

    /**
     * Return a {@link List} of {@link WalletDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<WalletDTO> findByCriteria(WalletCriteria criteria) {
        LOG.debug("find by criteria : {}", criteria);
        final Specification<Wallet> specification = createSpecification(criteria);
        return walletMapper.toDto(walletRepository.findAll(specification));
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(WalletCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Wallet> specification = createSpecification(criteria);
        return walletRepository.count(specification);
    }

    /**
     * Function to convert {@link WalletCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Wallet> createSpecification(WalletCriteria criteria) {
        Specification<Wallet> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Wallet_.id),
                buildStringSpecification(criteria.getAccountNumber(), Wallet_.accountNumber),
                buildRangeSpecification(criteria.getBalance(), Wallet_.balance),
                buildStringSpecification(criteria.getCurrency(), Wallet_.currency),
                buildRangeSpecification(criteria.getCreatedAt(), Wallet_.createdAt),
                buildSpecification(criteria.getUserId(), root -> root.join(Wallet_.user, JoinType.LEFT).get(User_.id))
            );
        }
        return specification;
    }
}
