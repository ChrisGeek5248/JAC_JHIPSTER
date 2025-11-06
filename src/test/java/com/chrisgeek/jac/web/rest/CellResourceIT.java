package com.chrisgeek.jac.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

import com.chrisgeek.jac.IntegrationTest;
import com.chrisgeek.jac.domain.Cell;
import com.chrisgeek.jac.repository.CellRepository;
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
 * Integration tests for the {@link CellResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class CellResourceIT {

    private static final LocalDate DEFAULT_START_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_START_DATE = LocalDate.now(ZoneId.systemDefault());

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/cells";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private CellRepository cellRepository;

    @Mock
    private CellRepository cellRepositoryMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private Cell cell;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Cell createEntity(EntityManager em) {
        Cell cell = new Cell().startDate(DEFAULT_START_DATE).description(DEFAULT_DESCRIPTION);
        return cell;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Cell createUpdatedEntity(EntityManager em) {
        Cell cell = new Cell().startDate(UPDATED_START_DATE).description(UPDATED_DESCRIPTION);
        return cell;
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(Cell.class).block();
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
        cell = createEntity(em);
    }

    @Test
    void createCell() throws Exception {
        int databaseSizeBeforeCreate = cellRepository.findAll().collectList().block().size();
        // Create the Cell
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(cell))
            .exchange()
            .expectStatus()
            .isCreated();

        // Validate the Cell in the database
        List<Cell> cellList = cellRepository.findAll().collectList().block();
        assertThat(cellList).hasSize(databaseSizeBeforeCreate + 1);
        Cell testCell = cellList.get(cellList.size() - 1);
        assertThat(testCell.getStartDate()).isEqualTo(DEFAULT_START_DATE);
        assertThat(testCell.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
    }

    @Test
    void createCellWithExistingId() throws Exception {
        // Create the Cell with an existing ID
        cell.setId(1L);

        int databaseSizeBeforeCreate = cellRepository.findAll().collectList().block().size();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(cell))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Cell in the database
        List<Cell> cellList = cellRepository.findAll().collectList().block();
        assertThat(cellList).hasSize(databaseSizeBeforeCreate);
    }

    @Test
    void getAllCells() {
        // Initialize the database
        cellRepository.save(cell).block();

        // Get all the cellList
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
            .value(hasItem(cell.getId().intValue()))
            .jsonPath("$.[*].startDate")
            .value(hasItem(DEFAULT_START_DATE.toString()))
            .jsonPath("$.[*].description")
            .value(hasItem(DEFAULT_DESCRIPTION));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCellsWithEagerRelationshipsIsEnabled() {
        when(cellRepositoryMock.findAllWithEagerRelationships(any())).thenReturn(Flux.empty());

        webTestClient.get().uri(ENTITY_API_URL + "?eagerload=true").exchange().expectStatus().isOk();

        verify(cellRepositoryMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCellsWithEagerRelationshipsIsNotEnabled() {
        when(cellRepositoryMock.findAllWithEagerRelationships(any())).thenReturn(Flux.empty());

        webTestClient.get().uri(ENTITY_API_URL + "?eagerload=false").exchange().expectStatus().isOk();
        verify(cellRepositoryMock, times(1)).findAllWithEagerRelationships(any());
    }

    @Test
    void getCell() {
        // Initialize the database
        cellRepository.save(cell).block();

        // Get the cell
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, cell.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(cell.getId().intValue()))
            .jsonPath("$.startDate")
            .value(is(DEFAULT_START_DATE.toString()))
            .jsonPath("$.description")
            .value(is(DEFAULT_DESCRIPTION));
    }

    @Test
    void getNonExistingCell() {
        // Get the cell
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingCell() throws Exception {
        // Initialize the database
        cellRepository.save(cell).block();

        int databaseSizeBeforeUpdate = cellRepository.findAll().collectList().block().size();

        // Update the cell
        Cell updatedCell = cellRepository.findById(cell.getId()).block();
        updatedCell.startDate(UPDATED_START_DATE).description(UPDATED_DESCRIPTION);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, updatedCell.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(updatedCell))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Cell in the database
        List<Cell> cellList = cellRepository.findAll().collectList().block();
        assertThat(cellList).hasSize(databaseSizeBeforeUpdate);
        Cell testCell = cellList.get(cellList.size() - 1);
        assertThat(testCell.getStartDate()).isEqualTo(UPDATED_START_DATE);
        assertThat(testCell.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
    }

    @Test
    void putNonExistingCell() throws Exception {
        int databaseSizeBeforeUpdate = cellRepository.findAll().collectList().block().size();
        cell.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, cell.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(cell))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Cell in the database
        List<Cell> cellList = cellRepository.findAll().collectList().block();
        assertThat(cellList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchCell() throws Exception {
        int databaseSizeBeforeUpdate = cellRepository.findAll().collectList().block().size();
        cell.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(cell))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Cell in the database
        List<Cell> cellList = cellRepository.findAll().collectList().block();
        assertThat(cellList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamCell() throws Exception {
        int databaseSizeBeforeUpdate = cellRepository.findAll().collectList().block().size();
        cell.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(cell))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Cell in the database
        List<Cell> cellList = cellRepository.findAll().collectList().block();
        assertThat(cellList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateCellWithPatch() throws Exception {
        // Initialize the database
        cellRepository.save(cell).block();

        int databaseSizeBeforeUpdate = cellRepository.findAll().collectList().block().size();

        // Update the cell using partial update
        Cell partialUpdatedCell = new Cell();
        partialUpdatedCell.setId(cell.getId());

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedCell.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedCell))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Cell in the database
        List<Cell> cellList = cellRepository.findAll().collectList().block();
        assertThat(cellList).hasSize(databaseSizeBeforeUpdate);
        Cell testCell = cellList.get(cellList.size() - 1);
        assertThat(testCell.getStartDate()).isEqualTo(DEFAULT_START_DATE);
        assertThat(testCell.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
    }

    @Test
    void fullUpdateCellWithPatch() throws Exception {
        // Initialize the database
        cellRepository.save(cell).block();

        int databaseSizeBeforeUpdate = cellRepository.findAll().collectList().block().size();

        // Update the cell using partial update
        Cell partialUpdatedCell = new Cell();
        partialUpdatedCell.setId(cell.getId());

        partialUpdatedCell.startDate(UPDATED_START_DATE).description(UPDATED_DESCRIPTION);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedCell.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedCell))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Cell in the database
        List<Cell> cellList = cellRepository.findAll().collectList().block();
        assertThat(cellList).hasSize(databaseSizeBeforeUpdate);
        Cell testCell = cellList.get(cellList.size() - 1);
        assertThat(testCell.getStartDate()).isEqualTo(UPDATED_START_DATE);
        assertThat(testCell.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
    }

    @Test
    void patchNonExistingCell() throws Exception {
        int databaseSizeBeforeUpdate = cellRepository.findAll().collectList().block().size();
        cell.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, cell.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(cell))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Cell in the database
        List<Cell> cellList = cellRepository.findAll().collectList().block();
        assertThat(cellList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchCell() throws Exception {
        int databaseSizeBeforeUpdate = cellRepository.findAll().collectList().block().size();
        cell.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(cell))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Cell in the database
        List<Cell> cellList = cellRepository.findAll().collectList().block();
        assertThat(cellList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamCell() throws Exception {
        int databaseSizeBeforeUpdate = cellRepository.findAll().collectList().block().size();
        cell.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(cell))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Cell in the database
        List<Cell> cellList = cellRepository.findAll().collectList().block();
        assertThat(cellList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteCell() {
        // Initialize the database
        cellRepository.save(cell).block();

        int databaseSizeBeforeDelete = cellRepository.findAll().collectList().block().size();

        // Delete the cell
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, cell.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        List<Cell> cellList = cellRepository.findAll().collectList().block();
        assertThat(cellList).hasSize(databaseSizeBeforeDelete - 1);
    }
}
