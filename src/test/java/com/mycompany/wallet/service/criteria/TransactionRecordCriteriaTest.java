package com.mycompany.wallet.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class TransactionRecordCriteriaTest {

    @Test
    void newTransactionRecordCriteriaHasAllFiltersNullTest() {
        var transactionRecordCriteria = new TransactionRecordCriteria();
        assertThat(transactionRecordCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void transactionRecordCriteriaFluentMethodsCreatesFiltersTest() {
        var transactionRecordCriteria = new TransactionRecordCriteria();

        setAllFilters(transactionRecordCriteria);

        assertThat(transactionRecordCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void transactionRecordCriteriaCopyCreatesNullFilterTest() {
        var transactionRecordCriteria = new TransactionRecordCriteria();
        var copy = transactionRecordCriteria.copy();

        assertThat(transactionRecordCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(transactionRecordCriteria)
        );
    }

    @Test
    void transactionRecordCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var transactionRecordCriteria = new TransactionRecordCriteria();
        setAllFilters(transactionRecordCriteria);

        var copy = transactionRecordCriteria.copy();

        assertThat(transactionRecordCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(transactionRecordCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var transactionRecordCriteria = new TransactionRecordCriteria();

        assertThat(transactionRecordCriteria).hasToString("TransactionRecordCriteria{}");
    }

    private static void setAllFilters(TransactionRecordCriteria transactionRecordCriteria) {
        transactionRecordCriteria.id();
        transactionRecordCriteria.transactionId();
        transactionRecordCriteria.amount();
        transactionRecordCriteria.description();
        transactionRecordCriteria.status();
        transactionRecordCriteria.timestamp();
        transactionRecordCriteria.walletId();
        transactionRecordCriteria.typeId();
        transactionRecordCriteria.distinct();
    }

    private static Condition<TransactionRecordCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getTransactionId()) &&
                condition.apply(criteria.getAmount()) &&
                condition.apply(criteria.getDescription()) &&
                condition.apply(criteria.getStatus()) &&
                condition.apply(criteria.getTimestamp()) &&
                condition.apply(criteria.getWalletId()) &&
                condition.apply(criteria.getTypeId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<TransactionRecordCriteria> copyFiltersAre(
        TransactionRecordCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getTransactionId(), copy.getTransactionId()) &&
                condition.apply(criteria.getAmount(), copy.getAmount()) &&
                condition.apply(criteria.getDescription(), copy.getDescription()) &&
                condition.apply(criteria.getStatus(), copy.getStatus()) &&
                condition.apply(criteria.getTimestamp(), copy.getTimestamp()) &&
                condition.apply(criteria.getWalletId(), copy.getWalletId()) &&
                condition.apply(criteria.getTypeId(), copy.getTypeId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
