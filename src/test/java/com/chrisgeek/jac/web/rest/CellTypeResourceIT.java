package com.chrisgeek.jac.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;

import com.chrisgeek.jac.IntegrationTest;
import com.chrisgeek.jac.domain.CellType;
import com.chrisgeek.jac.repository.CellTypeRepository;
import com.chrisgeek.jac.repository.EntityManager;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.reactive.server.WebTestClient;

/**
 * Integration tests for the {@link CellTypeResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class CellTypeResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/cell-types";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private CellTypeRepository cellTypeRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private CellType cellType;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CellType createEntity(EntityManager em) {
        CellType cellType = new CellType().name(DEFAULT_NAME);
        return cellType;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CellType createUpdatedEntity(EntityManager em) {
        CellType cellType = new CellType().name(UPDATED_NAME);
        return cellType;
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(CellType.class).block();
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
        cellType = createEntity(em);
    }

    @Test
    void createCellType() throws Exception {
        int databaseSizeBeforeCreate = cellTypeRepository.findAll().collectList().block().size();
        // Create the CellType
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(cellType))
            .exchange()
            .expectStatus()
            .isCreated();

        // Validate the CellType in the database
        List<CellType> cellTypeList = cellTypeRepository.findAll().collectList().block();
        assertThat(cellTypeList).hasSize(databaseSizeBeforeCreate + 1);
        CellType testCellType = cellTypeList.get(cellTypeList.size() - 1);
        assertThat(testCellType.getName()).isEqualTo(DEFAULT_NAME);
    }

    @Test
    void createCellTypeWithExistingId() throws Exception {
        // Create the CellType with an existing ID
        cellType.setId(1L);

        int databaseSizeBeforeCreate = cellTypeRepository.findAll().collectList().block().size();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(cellType))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the CellType in the database
        List<CellType> cellTypeList = cellTypeRepository.findAll().collectList().block();
        assertThat(cellTypeList).hasSize(databaseSizeBeforeCreate);
    }

    @Test
    void checkNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = cellTypeRepository.findAll().collectList().block().size();
        // set the field null
        cellType.setName(null);

        // Create the CellType, which fails.

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(cellType))
            .exchange()
            .expectStatus()
            .isBadRequest();

        List<CellType> cellTypeList = cellTypeRepository.findAll().collectList().block();
        assertThat(cellTypeList).hasSize(databaseSizeBeforeTest);
    }

    @Test
    void getAllCellTypes() {
        // Initialize the database
        cellTypeRepository.save(cellType).block();

        // Get all the cellTypeList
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
            .value(hasItem(cellType.getId().intValue()))
            .jsonPath("$.[*].name")
            .value(hasItem(DEFAULT_NAME));
    }

    @Test
    void getCellType() {
        // Initialize the database
        cellTypeRepository.save(cellType).block();

        // Get the cellType
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, cellType.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(cellType.getId().intValue()))
            .jsonPath("$.name")
            .value(is(DEFAULT_NAME));
    }

    @Test
    void getNonExistingCellType() {
        // Get the cellType
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingCellType() throws Exception {
        // Initialize the database
        cellTypeRepository.save(cellType).block();

        int databaseSizeBeforeUpdate = cellTypeRepository.findAll().collectList().block().size();

        // Update the cellType
        CellType updatedCellType = cellTypeRepository.findById(cellType.getId()).block();
        updatedCellType.name(UPDATED_NAME);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, updatedCellType.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(updatedCellType))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the CellType in the database
        List<CellType> cellTypeList = cellTypeRepository.findAll().collectList().block();
        assertThat(cellTypeList).hasSize(databaseSizeBeforeUpdate);
        CellType testCellType = cellTypeList.get(cellTypeList.size() - 1);
        assertThat(testCellType.getName()).isEqualTo(UPDATED_NAME);
    }

    @Test
    void putNonExistingCellType() throws Exception {
        int databaseSizeBeforeUpdate = cellTypeRepository.findAll().collectList().block().size();
        cellType.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, cellType.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(cellType))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the CellType in the database
        List<CellType> cellTypeList = cellTypeRepository.findAll().collectList().block();
        assertThat(cellTypeList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchCellType() throws Exception {
        int databaseSizeBeforeUpdate = cellTypeRepository.findAll().collectList().block().size();
        cellType.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(cellType))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the CellType in the database
        List<CellType> cellTypeList = cellTypeRepository.findAll().collectList().block();
        assertThat(cellTypeList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamCellType() throws Exception {
        int databaseSizeBeforeUpdate = cellTypeRepository.findAll().collectList().block().size();
        cellType.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(cellType))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the CellType in the database
        List<CellType> cellTypeList = cellTypeRepository.findAll().collectList().block();
        assertThat(cellTypeList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateCellTypeWithPatch() throws Exception {
        // Initialize the database
        cellTypeRepository.save(cellType).block();

        int databaseSizeBeforeUpdate = cellTypeRepository.findAll().collectList().block().size();

        // Update the cellType using partial update
        CellType partialUpdatedCellType = new CellType();
        partialUpdatedCellType.setId(cellType.getId());

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedCellType.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedCellType))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the CellType in the database
        List<CellType> cellTypeList = cellTypeRepository.findAll().collectList().block();
        assertThat(cellTypeList).hasSize(databaseSizeBeforeUpdate);
        CellType testCellType = cellTypeList.get(cellTypeList.size() - 1);
        assertThat(testCellType.getName()).isEqualTo(DEFAULT_NAME);
    }

    @Test
    void fullUpdateCellTypeWithPatch() throws Exception {
        // Initialize the database
        cellTypeRepository.save(cellType).block();

        int databaseSizeBeforeUpdate = cellTypeRepository.findAll().collectList().block().size();

        // Update the cellType using partial update
        CellType partialUpdatedCellType = new CellType();
        partialUpdatedCellType.setId(cellType.getId());

        partialUpdatedCellType.name(UPDATED_NAME);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedCellType.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedCellType))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the CellType in the database
        List<CellType> cellTypeList = cellTypeRepository.findAll().collectList().block();
        assertThat(cellTypeList).hasSize(databaseSizeBeforeUpdate);
        CellType testCellType = cellTypeList.get(cellTypeList.size() - 1);
        assertThat(testCellType.getName()).isEqualTo(UPDATED_NAME);
    }

    @Test
    void patchNonExistingCellType() throws Exception {
        int databaseSizeBeforeUpdate = cellTypeRepository.findAll().collectList().block().size();
        cellType.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, cellType.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(cellType))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the CellType in the database
        List<CellType> cellTypeList = cellTypeRepository.findAll().collectList().block();
        assertThat(cellTypeList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchCellType() throws Exception {
        int databaseSizeBeforeUpdate = cellTypeRepository.findAll().collectList().block().size();
        cellType.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(cellType))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the CellType in the database
        List<CellType> cellTypeList = cellTypeRepository.findAll().collectList().block();
        assertThat(cellTypeList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamCellType() throws Exception {
        int databaseSizeBeforeUpdate = cellTypeRepository.findAll().collectList().block().size();
        cellType.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(cellType))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the CellType in the database
        List<CellType> cellTypeList = cellTypeRepository.findAll().collectList().block();
        assertThat(cellTypeList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteCellType() {
        // Initialize the database
        cellTypeRepository.save(cellType).block();

        int databaseSizeBeforeDelete = cellTypeRepository.findAll().collectList().block().size();

        // Delete the cellType
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, cellType.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        List<CellType> cellTypeList = cellTypeRepository.findAll().collectList().block();
        assertThat(cellTypeList).hasSize(databaseSizeBeforeDelete - 1);
    }
}
