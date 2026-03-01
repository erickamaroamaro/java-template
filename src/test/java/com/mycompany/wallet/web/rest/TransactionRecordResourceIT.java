package com.mycompany.wallet.web.rest;

import static com.mycompany.wallet.domain.TransactionRecordAsserts.*;
import static com.mycompany.wallet.web.rest.TestUtil.createUpdateProxyForBean;
import static com.mycompany.wallet.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.wallet.IntegrationTest;
import com.mycompany.wallet.domain.TransactionRecord;
import com.mycompany.wallet.domain.TransactionType;
import com.mycompany.wallet.domain.Wallet;
import com.mycompany.wallet.domain.enumeration.TransactionStatus;
import com.mycompany.wallet.repository.TransactionRecordRepository;
import com.mycompany.wallet.service.TransactionRecordService;
import com.mycompany.wallet.service.dto.TransactionRecordDTO;
import com.mycompany.wallet.service.mapper.TransactionRecordMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link TransactionRecordResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class TransactionRecordResourceIT {

    private static final String DEFAULT_TRANSACTION_ID = "AAAAAAAAAA";
    private static final String UPDATED_TRANSACTION_ID = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_AMOUNT = new BigDecimal(1);
    private static final BigDecimal UPDATED_AMOUNT = new BigDecimal(2);
    private static final BigDecimal SMALLER_AMOUNT = new BigDecimal(1 - 1);

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final TransactionStatus DEFAULT_STATUS = TransactionStatus.PENDING;
    private static final TransactionStatus UPDATED_STATUS = TransactionStatus.COMPLETED;

    private static final Instant DEFAULT_TIMESTAMP = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_TIMESTAMP = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/transaction-records";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private TransactionRecordRepository transactionRecordRepository;

    @Mock
    private TransactionRecordRepository transactionRecordRepositoryMock;

    @Autowired
    private TransactionRecordMapper transactionRecordMapper;

    @Mock
    private TransactionRecordService transactionRecordServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restTransactionRecordMockMvc;

    private TransactionRecord transactionRecord;

    private TransactionRecord insertedTransactionRecord;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static TransactionRecord createEntity() {
        return new TransactionRecord()
            .transactionId(DEFAULT_TRANSACTION_ID)
            .amount(DEFAULT_AMOUNT)
            .description(DEFAULT_DESCRIPTION)
            .status(DEFAULT_STATUS)
            .timestamp(DEFAULT_TIMESTAMP);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static TransactionRecord createUpdatedEntity() {
        return new TransactionRecord()
            .transactionId(UPDATED_TRANSACTION_ID)
            .amount(UPDATED_AMOUNT)
            .description(UPDATED_DESCRIPTION)
            .status(UPDATED_STATUS)
            .timestamp(UPDATED_TIMESTAMP);
    }

    @BeforeEach
    void initTest() {
        transactionRecord = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedTransactionRecord != null) {
            transactionRecordRepository.delete(insertedTransactionRecord);
            insertedTransactionRecord = null;
        }
    }

    @Test
    @Transactional
    void createTransactionRecord() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the TransactionRecord
        TransactionRecordDTO transactionRecordDTO = transactionRecordMapper.toDto(transactionRecord);
        var returnedTransactionRecordDTO = om.readValue(
            restTransactionRecordMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transactionRecordDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            TransactionRecordDTO.class
        );

        // Validate the TransactionRecord in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedTransactionRecord = transactionRecordMapper.toEntity(returnedTransactionRecordDTO);
        assertTransactionRecordUpdatableFieldsEquals(returnedTransactionRecord, getPersistedTransactionRecord(returnedTransactionRecord));

        insertedTransactionRecord = returnedTransactionRecord;
    }

    @Test
    @Transactional
    void createTransactionRecordWithExistingId() throws Exception {
        // Create the TransactionRecord with an existing ID
        transactionRecord.setId(1L);
        TransactionRecordDTO transactionRecordDTO = transactionRecordMapper.toDto(transactionRecord);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restTransactionRecordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transactionRecordDTO)))
            .andExpect(status().isBadRequest());

        // Validate the TransactionRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTransactionIdIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        transactionRecord.setTransactionId(null);

        // Create the TransactionRecord, which fails.
        TransactionRecordDTO transactionRecordDTO = transactionRecordMapper.toDto(transactionRecord);

        restTransactionRecordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transactionRecordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkAmountIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        transactionRecord.setAmount(null);

        // Create the TransactionRecord, which fails.
        TransactionRecordDTO transactionRecordDTO = transactionRecordMapper.toDto(transactionRecord);

        restTransactionRecordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transactionRecordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        transactionRecord.setStatus(null);

        // Create the TransactionRecord, which fails.
        TransactionRecordDTO transactionRecordDTO = transactionRecordMapper.toDto(transactionRecord);

        restTransactionRecordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transactionRecordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTimestampIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        transactionRecord.setTimestamp(null);

        // Create the TransactionRecord, which fails.
        TransactionRecordDTO transactionRecordDTO = transactionRecordMapper.toDto(transactionRecord);

        restTransactionRecordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transactionRecordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllTransactionRecords() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList
        restTransactionRecordMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(transactionRecord.getId().intValue())))
            .andExpect(jsonPath("$.[*].transactionId").value(hasItem(DEFAULT_TRANSACTION_ID)))
            .andExpect(jsonPath("$.[*].amount").value(hasItem(sameNumber(DEFAULT_AMOUNT))))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].timestamp").value(hasItem(DEFAULT_TIMESTAMP.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTransactionRecordsWithEagerRelationshipsIsEnabled() throws Exception {
        when(transactionRecordServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTransactionRecordMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(transactionRecordServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTransactionRecordsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(transactionRecordServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTransactionRecordMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(transactionRecordRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getTransactionRecord() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get the transactionRecord
        restTransactionRecordMockMvc
            .perform(get(ENTITY_API_URL_ID, transactionRecord.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(transactionRecord.getId().intValue()))
            .andExpect(jsonPath("$.transactionId").value(DEFAULT_TRANSACTION_ID))
            .andExpect(jsonPath("$.amount").value(sameNumber(DEFAULT_AMOUNT)))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.timestamp").value(DEFAULT_TIMESTAMP.toString()));
    }

    @Test
    @Transactional
    void getTransactionRecordsByIdFiltering() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        Long id = transactionRecord.getId();

        defaultTransactionRecordFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultTransactionRecordFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultTransactionRecordFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByTransactionIdIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where transactionId equals to
        defaultTransactionRecordFiltering(
            "transactionId.equals=" + DEFAULT_TRANSACTION_ID,
            "transactionId.equals=" + UPDATED_TRANSACTION_ID
        );
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByTransactionIdIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where transactionId in
        defaultTransactionRecordFiltering(
            "transactionId.in=" + DEFAULT_TRANSACTION_ID + "," + UPDATED_TRANSACTION_ID,
            "transactionId.in=" + UPDATED_TRANSACTION_ID
        );
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByTransactionIdIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where transactionId is not null
        defaultTransactionRecordFiltering("transactionId.specified=true", "transactionId.specified=false");
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByTransactionIdContainsSomething() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where transactionId contains
        defaultTransactionRecordFiltering(
            "transactionId.contains=" + DEFAULT_TRANSACTION_ID,
            "transactionId.contains=" + UPDATED_TRANSACTION_ID
        );
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByTransactionIdNotContainsSomething() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where transactionId does not contain
        defaultTransactionRecordFiltering(
            "transactionId.doesNotContain=" + UPDATED_TRANSACTION_ID,
            "transactionId.doesNotContain=" + DEFAULT_TRANSACTION_ID
        );
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByAmountIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where amount equals to
        defaultTransactionRecordFiltering("amount.equals=" + DEFAULT_AMOUNT, "amount.equals=" + UPDATED_AMOUNT);
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByAmountIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where amount in
        defaultTransactionRecordFiltering("amount.in=" + DEFAULT_AMOUNT + "," + UPDATED_AMOUNT, "amount.in=" + UPDATED_AMOUNT);
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByAmountIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where amount is not null
        defaultTransactionRecordFiltering("amount.specified=true", "amount.specified=false");
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByAmountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where amount is greater than or equal to
        defaultTransactionRecordFiltering("amount.greaterThanOrEqual=" + DEFAULT_AMOUNT, "amount.greaterThanOrEqual=" + UPDATED_AMOUNT);
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByAmountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where amount is less than or equal to
        defaultTransactionRecordFiltering("amount.lessThanOrEqual=" + DEFAULT_AMOUNT, "amount.lessThanOrEqual=" + SMALLER_AMOUNT);
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByAmountIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where amount is less than
        defaultTransactionRecordFiltering("amount.lessThan=" + UPDATED_AMOUNT, "amount.lessThan=" + DEFAULT_AMOUNT);
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByAmountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where amount is greater than
        defaultTransactionRecordFiltering("amount.greaterThan=" + SMALLER_AMOUNT, "amount.greaterThan=" + DEFAULT_AMOUNT);
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByDescriptionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where description equals to
        defaultTransactionRecordFiltering("description.equals=" + DEFAULT_DESCRIPTION, "description.equals=" + UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByDescriptionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where description in
        defaultTransactionRecordFiltering(
            "description.in=" + DEFAULT_DESCRIPTION + "," + UPDATED_DESCRIPTION,
            "description.in=" + UPDATED_DESCRIPTION
        );
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByDescriptionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where description is not null
        defaultTransactionRecordFiltering("description.specified=true", "description.specified=false");
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByDescriptionContainsSomething() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where description contains
        defaultTransactionRecordFiltering("description.contains=" + DEFAULT_DESCRIPTION, "description.contains=" + UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByDescriptionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where description does not contain
        defaultTransactionRecordFiltering(
            "description.doesNotContain=" + UPDATED_DESCRIPTION,
            "description.doesNotContain=" + DEFAULT_DESCRIPTION
        );
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where status equals to
        defaultTransactionRecordFiltering("status.equals=" + DEFAULT_STATUS, "status.equals=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByStatusIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where status in
        defaultTransactionRecordFiltering("status.in=" + DEFAULT_STATUS + "," + UPDATED_STATUS, "status.in=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where status is not null
        defaultTransactionRecordFiltering("status.specified=true", "status.specified=false");
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByTimestampIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where timestamp equals to
        defaultTransactionRecordFiltering("timestamp.equals=" + DEFAULT_TIMESTAMP, "timestamp.equals=" + UPDATED_TIMESTAMP);
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByTimestampIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where timestamp in
        defaultTransactionRecordFiltering(
            "timestamp.in=" + DEFAULT_TIMESTAMP + "," + UPDATED_TIMESTAMP,
            "timestamp.in=" + UPDATED_TIMESTAMP
        );
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByTimestampIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        // Get all the transactionRecordList where timestamp is not null
        defaultTransactionRecordFiltering("timestamp.specified=true", "timestamp.specified=false");
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByWalletIsEqualToSomething() throws Exception {
        Wallet wallet;
        if (TestUtil.findAll(em, Wallet.class).isEmpty()) {
            transactionRecordRepository.saveAndFlush(transactionRecord);
            wallet = WalletResourceIT.createEntity();
        } else {
            wallet = TestUtil.findAll(em, Wallet.class).get(0);
        }
        em.persist(wallet);
        em.flush();
        transactionRecord.setWallet(wallet);
        transactionRecordRepository.saveAndFlush(transactionRecord);
        Long walletId = wallet.getId();
        // Get all the transactionRecordList where wallet equals to walletId
        defaultTransactionRecordShouldBeFound("walletId.equals=" + walletId);

        // Get all the transactionRecordList where wallet equals to (walletId + 1)
        defaultTransactionRecordShouldNotBeFound("walletId.equals=" + (walletId + 1));
    }

    @Test
    @Transactional
    void getAllTransactionRecordsByTypeIsEqualToSomething() throws Exception {
        TransactionType type;
        if (TestUtil.findAll(em, TransactionType.class).isEmpty()) {
            transactionRecordRepository.saveAndFlush(transactionRecord);
            type = TransactionTypeResourceIT.createEntity();
        } else {
            type = TestUtil.findAll(em, TransactionType.class).get(0);
        }
        em.persist(type);
        em.flush();
        transactionRecord.setType(type);
        transactionRecordRepository.saveAndFlush(transactionRecord);
        Long typeId = type.getId();
        // Get all the transactionRecordList where type equals to typeId
        defaultTransactionRecordShouldBeFound("typeId.equals=" + typeId);

        // Get all the transactionRecordList where type equals to (typeId + 1)
        defaultTransactionRecordShouldNotBeFound("typeId.equals=" + (typeId + 1));
    }

    private void defaultTransactionRecordFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultTransactionRecordShouldBeFound(shouldBeFound);
        defaultTransactionRecordShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultTransactionRecordShouldBeFound(String filter) throws Exception {
        restTransactionRecordMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(transactionRecord.getId().intValue())))
            .andExpect(jsonPath("$.[*].transactionId").value(hasItem(DEFAULT_TRANSACTION_ID)))
            .andExpect(jsonPath("$.[*].amount").value(hasItem(sameNumber(DEFAULT_AMOUNT))))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].timestamp").value(hasItem(DEFAULT_TIMESTAMP.toString())));

        // Check, that the count call also returns 1
        restTransactionRecordMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultTransactionRecordShouldNotBeFound(String filter) throws Exception {
        restTransactionRecordMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restTransactionRecordMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingTransactionRecord() throws Exception {
        // Get the transactionRecord
        restTransactionRecordMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingTransactionRecord() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the transactionRecord
        TransactionRecord updatedTransactionRecord = transactionRecordRepository.findById(transactionRecord.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedTransactionRecord are not directly saved in db
        em.detach(updatedTransactionRecord);
        updatedTransactionRecord
            .transactionId(UPDATED_TRANSACTION_ID)
            .amount(UPDATED_AMOUNT)
            .description(UPDATED_DESCRIPTION)
            .status(UPDATED_STATUS)
            .timestamp(UPDATED_TIMESTAMP);
        TransactionRecordDTO transactionRecordDTO = transactionRecordMapper.toDto(updatedTransactionRecord);

        restTransactionRecordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, transactionRecordDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(transactionRecordDTO))
            )
            .andExpect(status().isOk());

        // Validate the TransactionRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedTransactionRecordToMatchAllProperties(updatedTransactionRecord);
    }

    @Test
    @Transactional
    void putNonExistingTransactionRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transactionRecord.setId(longCount.incrementAndGet());

        // Create the TransactionRecord
        TransactionRecordDTO transactionRecordDTO = transactionRecordMapper.toDto(transactionRecord);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTransactionRecordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, transactionRecordDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(transactionRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TransactionRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchTransactionRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transactionRecord.setId(longCount.incrementAndGet());

        // Create the TransactionRecord
        TransactionRecordDTO transactionRecordDTO = transactionRecordMapper.toDto(transactionRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTransactionRecordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(transactionRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TransactionRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamTransactionRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transactionRecord.setId(longCount.incrementAndGet());

        // Create the TransactionRecord
        TransactionRecordDTO transactionRecordDTO = transactionRecordMapper.toDto(transactionRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTransactionRecordMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(transactionRecordDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the TransactionRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateTransactionRecordWithPatch() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the transactionRecord using partial update
        TransactionRecord partialUpdatedTransactionRecord = new TransactionRecord();
        partialUpdatedTransactionRecord.setId(transactionRecord.getId());

        partialUpdatedTransactionRecord.description(UPDATED_DESCRIPTION).status(UPDATED_STATUS);

        restTransactionRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTransactionRecord.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTransactionRecord))
            )
            .andExpect(status().isOk());

        // Validate the TransactionRecord in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTransactionRecordUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedTransactionRecord, transactionRecord),
            getPersistedTransactionRecord(transactionRecord)
        );
    }

    @Test
    @Transactional
    void fullUpdateTransactionRecordWithPatch() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the transactionRecord using partial update
        TransactionRecord partialUpdatedTransactionRecord = new TransactionRecord();
        partialUpdatedTransactionRecord.setId(transactionRecord.getId());

        partialUpdatedTransactionRecord
            .transactionId(UPDATED_TRANSACTION_ID)
            .amount(UPDATED_AMOUNT)
            .description(UPDATED_DESCRIPTION)
            .status(UPDATED_STATUS)
            .timestamp(UPDATED_TIMESTAMP);

        restTransactionRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTransactionRecord.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTransactionRecord))
            )
            .andExpect(status().isOk());

        // Validate the TransactionRecord in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTransactionRecordUpdatableFieldsEquals(
            partialUpdatedTransactionRecord,
            getPersistedTransactionRecord(partialUpdatedTransactionRecord)
        );
    }

    @Test
    @Transactional
    void patchNonExistingTransactionRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transactionRecord.setId(longCount.incrementAndGet());

        // Create the TransactionRecord
        TransactionRecordDTO transactionRecordDTO = transactionRecordMapper.toDto(transactionRecord);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTransactionRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, transactionRecordDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(transactionRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TransactionRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchTransactionRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transactionRecord.setId(longCount.incrementAndGet());

        // Create the TransactionRecord
        TransactionRecordDTO transactionRecordDTO = transactionRecordMapper.toDto(transactionRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTransactionRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(transactionRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TransactionRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamTransactionRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        transactionRecord.setId(longCount.incrementAndGet());

        // Create the TransactionRecord
        TransactionRecordDTO transactionRecordDTO = transactionRecordMapper.toDto(transactionRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTransactionRecordMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(transactionRecordDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the TransactionRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteTransactionRecord() throws Exception {
        // Initialize the database
        insertedTransactionRecord = transactionRecordRepository.saveAndFlush(transactionRecord);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the transactionRecord
        restTransactionRecordMockMvc
            .perform(delete(ENTITY_API_URL_ID, transactionRecord.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return transactionRecordRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected TransactionRecord getPersistedTransactionRecord(TransactionRecord transactionRecord) {
        return transactionRecordRepository.findById(transactionRecord.getId()).orElseThrow();
    }

    protected void assertPersistedTransactionRecordToMatchAllProperties(TransactionRecord expectedTransactionRecord) {
        assertTransactionRecordAllPropertiesEquals(expectedTransactionRecord, getPersistedTransactionRecord(expectedTransactionRecord));
    }

    protected void assertPersistedTransactionRecordToMatchUpdatableProperties(TransactionRecord expectedTransactionRecord) {
        assertTransactionRecordAllUpdatablePropertiesEquals(
            expectedTransactionRecord,
            getPersistedTransactionRecord(expectedTransactionRecord)
        );
    }
}
