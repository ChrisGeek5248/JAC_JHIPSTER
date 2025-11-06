package com.chrisgeek.jac.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

import com.chrisgeek.jac.IntegrationTest;
import com.chrisgeek.jac.domain.AlmaHistory;
import com.chrisgeek.jac.repository.AlmaHistoryRepository;
import com.chrisgeek.jac.repository.EntityManager;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;

/**
 * Integration tests for the {@link AlmaHistoryResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class AlmaHistoryResourceIT {

    private static final LocalDate DEFAULT_FECHA = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_FECHA = LocalDate.now(ZoneId.systemDefault());

    private static final LocalDate DEFAULT_FECHAFIN = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_FECHAFIN = LocalDate.now(ZoneId.systemDefault());

    private static final Integer DEFAULT_SECTOR = 1;
    private static final Integer UPDATED_SECTOR = 2;

    private static final String DEFAULT_CODIGOCELUPAZ = "AAAAAAAAAA";
    private static final String UPDATED_CODIGOCELUPAZ = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/alma-histories";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private AlmaHistoryRepository almaHistoryRepository;

    @Mock
    private AlmaHistoryRepository almaHistoryRepositoryMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private AlmaHistory almaHistory;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AlmaHistory createEntity(EntityManager em) {
        AlmaHistory almaHistory = new AlmaHistory()
            .fecha(DEFAULT_FECHA)
            .fechafin(DEFAULT_FECHAFIN)
            .sector(DEFAULT_SECTOR)
            .codigocelupaz(DEFAULT_CODIGOCELUPAZ);
        return almaHistory;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AlmaHistory createUpdatedEntity(EntityManager em) {
        AlmaHistory almaHistory = new AlmaHistory()
            .fecha(UPDATED_FECHA)
            .fechafin(UPDATED_FECHAFIN)
            .sector(UPDATED_SECTOR)
            .codigocelupaz(UPDATED_CODIGOCELUPAZ);
        return almaHistory;
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(AlmaHistory.class).block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
    }

    @AfterEach
    public void cleanup() {
        deleteEntities(em);
    }

    @BeforeEach
    public void initTest() {
        deleteEntities(em);
        almaHistory = createEntity(em);
    }

    @Test
    void createAlmaHistory() throws Exception {
        int databaseSizeBeforeCreate = almaHistoryRepository.findAll().collectList().block().size();
        // Create the AlmaHistory
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(almaHistory))
            .exchange()
            .expectStatus()
            .isCreated();

        // Validate the AlmaHistory in the database
        List<AlmaHistory> almaHistoryList = almaHistoryRepository.findAll().collectList().block();
        assertThat(almaHistoryList).hasSize(databaseSizeBeforeCreate + 1);
        AlmaHistory testAlmaHistory = almaHistoryList.get(almaHistoryList.size() - 1);
        assertThat(testAlmaHistory.getFecha()).isEqualTo(DEFAULT_FECHA);
        assertThat(testAlmaHistory.getFechafin()).isEqualTo(DEFAULT_FECHAFIN);
        assertThat(testAlmaHistory.getSector()).isEqualTo(DEFAULT_SECTOR);
        assertThat(testAlmaHistory.getCodigocelupaz()).isEqualTo(DEFAULT_CODIGOCELUPAZ);
    }

    @Test
    void createAlmaHistoryWithExistingId() throws Exception {
        // Create the AlmaHistory with an existing ID
        almaHistory.setId(1L);

        int databaseSizeBeforeCreate = almaHistoryRepository.findAll().collectList().block().size();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(almaHistory))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the AlmaHistory in the database
        List<AlmaHistory> almaHistoryList = almaHistoryRepository.findAll().collectList().block();
        assertThat(almaHistoryList).hasSize(databaseSizeBeforeCreate);
    }

    @Test
    void checkFechaIsRequired() throws Exception {
        int databaseSizeBeforeTest = almaHistoryRepository.findAll().collectList().block().size();
        // set the field null
        almaHistory.setFecha(null);

        // Create the AlmaHistory, which fails.

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(almaHistory))
            .exchange()
            .expectStatus()
            .isBadRequest();

        List<AlmaHistory> almaHistoryList = almaHistoryRepository.findAll().collectList().block();
        assertThat(almaHistoryList).hasSize(databaseSizeBeforeTest);
    }

    @Test
    void checkFechafinIsRequired() throws Exception {
        int databaseSizeBeforeTest = almaHistoryRepository.findAll().collectList().block().size();
        // set the field null
        almaHistory.setFechafin(null);

        // Create the AlmaHistory, which fails.

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(almaHistory))
            .exchange()
            .expectStatus()
            .isBadRequest();

        List<AlmaHistory> almaHistoryList = almaHistoryRepository.findAll().collectList().block();
        assertThat(almaHistoryList).hasSize(databaseSizeBeforeTest);
    }

    @Test
    void getAllAlmaHistories() {
        // Initialize the database
        almaHistoryRepository.save(almaHistory).block();

        // Get all the almaHistoryList
        webTestClient
            .get()
            .uri(ENTITY_API_URL + "?sort=id,desc")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.[*].id")
            .value(hasItem(almaHistory.getId().intValue()))
            .jsonPath("$.[*].fecha")
            .value(hasItem(DEFAULT_FECHA.toString()))
            .jsonPath("$.[*].fechafin")
            .value(hasItem(DEFAULT_FECHAFIN.toString()))
            .jsonPath("$.[*].sector")
            .value(hasItem(DEFAULT_SECTOR))
            .jsonPath("$.[*].codigocelupaz")
            .value(hasItem(DEFAULT_CODIGOCELUPAZ));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAlmaHistoriesWithEagerRelationshipsIsEnabled() {
        when(almaHistoryRepositoryMock.findAllWithEagerRelationships(any())).thenReturn(Flux.empty());

        webTestClient.get().uri(ENTITY_API_URL + "?eagerload=true").exchange().expectStatus().isOk();

        verify(almaHistoryRepositoryMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAlmaHistoriesWithEagerRelationshipsIsNotEnabled() {
        when(almaHistoryRepositoryMock.findAllWithEagerRelationships(any())).thenReturn(Flux.empty());

        webTestClient.get().uri(ENTITY_API_URL + "?eagerload=false").exchange().expectStatus().isOk();
        verify(almaHistoryRepositoryMock, times(1)).findAllWithEagerRelationships(any());
    }

    @Test
    void getAlmaHistory() {
        // Initialize the database
        almaHistoryRepository.save(almaHistory).block();

        // Get the almaHistory
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, almaHistory.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(almaHistory.getId().intValue()))
            .jsonPath("$.fecha")
            .value(is(DEFAULT_FECHA.toString()))
            .jsonPath("$.fechafin")
            .value(is(DEFAULT_FECHAFIN.toString()))
            .jsonPath("$.sector")
            .value(is(DEFAULT_SECTOR))
            .jsonPath("$.codigocelupaz")
            .value(is(DEFAULT_CODIGOCELUPAZ));
    }

    @Test
    void getNonExistingAlmaHistory() {
        // Get the almaHistory
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingAlmaHistory() throws Exception {
        // Initialize the database
        almaHistoryRepository.save(almaHistory).block();

        int databaseSizeBeforeUpdate = almaHistoryRepository.findAll().collectList().block().size();

        // Update the almaHistory
        AlmaHistory updatedAlmaHistory = almaHistoryRepository.findById(almaHistory.getId()).block();
        updatedAlmaHistory.fecha(UPDATED_FECHA).fechafin(UPDATED_FECHAFIN).sector(UPDATED_SECTOR).codigocelupaz(UPDATED_CODIGOCELUPAZ);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, updatedAlmaHistory.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(updatedAlmaHistory))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the AlmaHistory in the database
        List<AlmaHistory> almaHistoryList = almaHistoryRepository.findAll().collectList().block();
        assertThat(almaHistoryList).hasSize(databaseSizeBeforeUpdate);
        AlmaHistory testAlmaHistory = almaHistoryList.get(almaHistoryList.size() - 1);
        assertThat(testAlmaHistory.getFecha()).isEqualTo(UPDATED_FECHA);
        assertThat(testAlmaHistory.getFechafin()).isEqualTo(UPDATED_FECHAFIN);
        assertThat(testAlmaHistory.getSector()).isEqualTo(UPDATED_SECTOR);
        assertThat(testAlmaHistory.getCodigocelupaz()).isEqualTo(UPDATED_CODIGOCELUPAZ);
    }

    @Test
    void putNonExistingAlmaHistory() throws Exception {
        int databaseSizeBeforeUpdate = almaHistoryRepository.findAll().collectList().block().size();
        almaHistory.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, almaHistory.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(almaHistory))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the AlmaHistory in the database
        List<AlmaHistory> almaHistoryList = almaHistoryRepository.findAll().collectList().block();
        assertThat(almaHistoryList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchAlmaHistory() throws Exception {
        int databaseSizeBeforeUpdate = almaHistoryRepository.findAll().collectList().block().size();
        almaHistory.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(almaHistory))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the AlmaHistory in the database
        List<AlmaHistory> almaHistoryList = almaHistoryRepository.findAll().collectList().block();
        assertThat(almaHistoryList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamAlmaHistory() throws Exception {
        int databaseSizeBeforeUpdate = almaHistoryRepository.findAll().collectList().block().size();
        almaHistory.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(almaHistory))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the AlmaHistory in the database
        List<AlmaHistory> almaHistoryList = almaHistoryRepository.findAll().collectList().block();
        assertThat(almaHistoryList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateAlmaHistoryWithPatch() throws Exception {
        // Initialize the database
        almaHistoryRepository.save(almaHistory).block();

        int databaseSizeBeforeUpdate = almaHistoryRepository.findAll().collectList().block().size();

        // Update the almaHistory using partial update
        AlmaHistory partialUpdatedAlmaHistory = new AlmaHistory();
        partialUpdatedAlmaHistory.setId(almaHistory.getId());

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedAlmaHistory.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedAlmaHistory))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the AlmaHistory in the database
        List<AlmaHistory> almaHistoryList = almaHistoryRepository.findAll().collectList().block();
        assertThat(almaHistoryList).hasSize(databaseSizeBeforeUpdate);
        AlmaHistory testAlmaHistory = almaHistoryList.get(almaHistoryList.size() - 1);
        assertThat(testAlmaHistory.getFecha()).isEqualTo(DEFAULT_FECHA);
        assertThat(testAlmaHistory.getFechafin()).isEqualTo(DEFAULT_FECHAFIN);
        assertThat(testAlmaHistory.getSector()).isEqualTo(DEFAULT_SECTOR);
        assertThat(testAlmaHistory.getCodigocelupaz()).isEqualTo(DEFAULT_CODIGOCELUPAZ);
    }

    @Test
    void fullUpdateAlmaHistoryWithPatch() throws Exception {
        // Initialize the database
        almaHistoryRepository.save(almaHistory).block();

        int databaseSizeBeforeUpdate = almaHistoryRepository.findAll().collectList().block().size();

        // Update the almaHistory using partial update
        AlmaHistory partialUpdatedAlmaHistory = new AlmaHistory();
        partialUpdatedAlmaHistory.setId(almaHistory.getId());

        partialUpdatedAlmaHistory
            .fecha(UPDATED_FECHA)
            .fechafin(UPDATED_FECHAFIN)
            .sector(UPDATED_SECTOR)
            .codigocelupaz(UPDATED_CODIGOCELUPAZ);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedAlmaHistory.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedAlmaHistory))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the AlmaHistory in the database
        List<AlmaHistory> almaHistoryList = almaHistoryRepository.findAll().collectList().block();
        assertThat(almaHistoryList).hasSize(databaseSizeBeforeUpdate);
        AlmaHistory testAlmaHistory = almaHistoryList.get(almaHistoryList.size() - 1);
        assertThat(testAlmaHistory.getFecha()).isEqualTo(UPDATED_FECHA);
        assertThat(testAlmaHistory.getFechafin()).isEqualTo(UPDATED_FECHAFIN);
        assertThat(testAlmaHistory.getSector()).isEqualTo(UPDATED_SECTOR);
        assertThat(testAlmaHistory.getCodigocelupaz()).isEqualTo(UPDATED_CODIGOCELUPAZ);
    }

    @Test
    void patchNonExistingAlmaHistory() throws Exception {
        int databaseSizeBeforeUpdate = almaHistoryRepository.findAll().collectList().block().size();
        almaHistory.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, almaHistory.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(almaHistory))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the AlmaHistory in the database
        List<AlmaHistory> almaHistoryList = almaHistoryRepository.findAll().collectList().block();
        assertThat(almaHistoryList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchAlmaHistory() throws Exception {
        int databaseSizeBeforeUpdate = almaHistoryRepository.findAll().collectList().block().size();
        almaHistory.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(almaHistory))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the AlmaHistory in the database
        List<AlmaHistory> almaHistoryList = almaHistoryRepository.findAll().collectList().block();
        assertThat(almaHistoryList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamAlmaHistory() throws Exception {
        int databaseSizeBeforeUpdate = almaHistoryRepository.findAll().collectList().block().size();
        almaHistory.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(almaHistory))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the AlmaHistory in the database
        List<AlmaHistory> almaHistoryList = almaHistoryRepository.findAll().collectList().block();
        assertThat(almaHistoryList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteAlmaHistory() {
        // Initialize the database
        almaHistoryRepository.save(almaHistory).block();

        int databaseSizeBeforeDelete = almaHistoryRepository.findAll().collectList().block().size();

        // Delete the almaHistory
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, almaHistory.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        List<AlmaHistory> almaHistoryList = almaHistoryRepository.findAll().collectList().block();
        assertThat(almaHistoryList).hasSize(databaseSizeBeforeDelete - 1);
    }
}
