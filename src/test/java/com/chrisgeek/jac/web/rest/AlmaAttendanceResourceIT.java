package com.chrisgeek.jac.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

import com.chrisgeek.jac.IntegrationTest;
import com.chrisgeek.jac.domain.AlmaAttendance;
import com.chrisgeek.jac.repository.AlmaAttendanceRepository;
import com.chrisgeek.jac.repository.EntityManager;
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
 * Integration tests for the {@link AlmaAttendanceResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class AlmaAttendanceResourceIT {

    private static final String DEFAULT_PERMISO = "AAAAAAAAAA";
    private static final String UPDATED_PERMISO = "BBBBBBBBBB";

    private static final Boolean DEFAULT_ASISTIO = false;
    private static final Boolean UPDATED_ASISTIO = true;

    private static final String DEFAULT_PRIVILEGIO = "AAAAAAAAAA";
    private static final String UPDATED_PRIVILEGIO = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/alma-attendances";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private AlmaAttendanceRepository almaAttendanceRepository;

    @Mock
    private AlmaAttendanceRepository almaAttendanceRepositoryMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private AlmaAttendance almaAttendance;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AlmaAttendance createEntity(EntityManager em) {
        AlmaAttendance almaAttendance = new AlmaAttendance()
            .permiso(DEFAULT_PERMISO)
            .asistio(DEFAULT_ASISTIO)
            .privilegio(DEFAULT_PRIVILEGIO);
        return almaAttendance;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AlmaAttendance createUpdatedEntity(EntityManager em) {
        AlmaAttendance almaAttendance = new AlmaAttendance()
            .permiso(UPDATED_PERMISO)
            .asistio(UPDATED_ASISTIO)
            .privilegio(UPDATED_PRIVILEGIO);
        return almaAttendance;
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(AlmaAttendance.class).block();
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
        almaAttendance = createEntity(em);
    }

    @Test
    void createAlmaAttendance() throws Exception {
        int databaseSizeBeforeCreate = almaAttendanceRepository.findAll().collectList().block().size();
        // Create the AlmaAttendance
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(almaAttendance))
            .exchange()
            .expectStatus()
            .isCreated();

        // Validate the AlmaAttendance in the database
        List<AlmaAttendance> almaAttendanceList = almaAttendanceRepository.findAll().collectList().block();
        assertThat(almaAttendanceList).hasSize(databaseSizeBeforeCreate + 1);
        AlmaAttendance testAlmaAttendance = almaAttendanceList.get(almaAttendanceList.size() - 1);
        assertThat(testAlmaAttendance.getPermiso()).isEqualTo(DEFAULT_PERMISO);
        assertThat(testAlmaAttendance.getAsistio()).isEqualTo(DEFAULT_ASISTIO);
        assertThat(testAlmaAttendance.getPrivilegio()).isEqualTo(DEFAULT_PRIVILEGIO);
    }

    @Test
    void createAlmaAttendanceWithExistingId() throws Exception {
        // Create the AlmaAttendance with an existing ID
        almaAttendance.setId(1L);

        int databaseSizeBeforeCreate = almaAttendanceRepository.findAll().collectList().block().size();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(almaAttendance))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the AlmaAttendance in the database
        List<AlmaAttendance> almaAttendanceList = almaAttendanceRepository.findAll().collectList().block();
        assertThat(almaAttendanceList).hasSize(databaseSizeBeforeCreate);
    }

    @Test
    void getAllAlmaAttendances() {
        // Initialize the database
        almaAttendanceRepository.save(almaAttendance).block();

        // Get all the almaAttendanceList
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
            .value(hasItem(almaAttendance.getId().intValue()))
            .jsonPath("$.[*].permiso")
            .value(hasItem(DEFAULT_PERMISO))
            .jsonPath("$.[*].asistio")
            .value(hasItem(DEFAULT_ASISTIO.booleanValue()))
            .jsonPath("$.[*].privilegio")
            .value(hasItem(DEFAULT_PRIVILEGIO));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAlmaAttendancesWithEagerRelationshipsIsEnabled() {
        when(almaAttendanceRepositoryMock.findAllWithEagerRelationships(any())).thenReturn(Flux.empty());

        webTestClient.get().uri(ENTITY_API_URL + "?eagerload=true").exchange().expectStatus().isOk();

        verify(almaAttendanceRepositoryMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAlmaAttendancesWithEagerRelationshipsIsNotEnabled() {
        when(almaAttendanceRepositoryMock.findAllWithEagerRelationships(any())).thenReturn(Flux.empty());

        webTestClient.get().uri(ENTITY_API_URL + "?eagerload=false").exchange().expectStatus().isOk();
        verify(almaAttendanceRepositoryMock, times(1)).findAllWithEagerRelationships(any());
    }

    @Test
    void getAlmaAttendance() {
        // Initialize the database
        almaAttendanceRepository.save(almaAttendance).block();

        // Get the almaAttendance
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, almaAttendance.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(almaAttendance.getId().intValue()))
            .jsonPath("$.permiso")
            .value(is(DEFAULT_PERMISO))
            .jsonPath("$.asistio")
            .value(is(DEFAULT_ASISTIO.booleanValue()))
            .jsonPath("$.privilegio")
            .value(is(DEFAULT_PRIVILEGIO));
    }

    @Test
    void getNonExistingAlmaAttendance() {
        // Get the almaAttendance
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingAlmaAttendance() throws Exception {
        // Initialize the database
        almaAttendanceRepository.save(almaAttendance).block();

        int databaseSizeBeforeUpdate = almaAttendanceRepository.findAll().collectList().block().size();

        // Update the almaAttendance
        AlmaAttendance updatedAlmaAttendance = almaAttendanceRepository.findById(almaAttendance.getId()).block();
        updatedAlmaAttendance.permiso(UPDATED_PERMISO).asistio(UPDATED_ASISTIO).privilegio(UPDATED_PRIVILEGIO);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, updatedAlmaAttendance.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(updatedAlmaAttendance))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the AlmaAttendance in the database
        List<AlmaAttendance> almaAttendanceList = almaAttendanceRepository.findAll().collectList().block();
        assertThat(almaAttendanceList).hasSize(databaseSizeBeforeUpdate);
        AlmaAttendance testAlmaAttendance = almaAttendanceList.get(almaAttendanceList.size() - 1);
        assertThat(testAlmaAttendance.getPermiso()).isEqualTo(UPDATED_PERMISO);
        assertThat(testAlmaAttendance.getAsistio()).isEqualTo(UPDATED_ASISTIO);
        assertThat(testAlmaAttendance.getPrivilegio()).isEqualTo(UPDATED_PRIVILEGIO);
    }

    @Test
    void putNonExistingAlmaAttendance() throws Exception {
        int databaseSizeBeforeUpdate = almaAttendanceRepository.findAll().collectList().block().size();
        almaAttendance.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, almaAttendance.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(almaAttendance))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the AlmaAttendance in the database
        List<AlmaAttendance> almaAttendanceList = almaAttendanceRepository.findAll().collectList().block();
        assertThat(almaAttendanceList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchAlmaAttendance() throws Exception {
        int databaseSizeBeforeUpdate = almaAttendanceRepository.findAll().collectList().block().size();
        almaAttendance.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(almaAttendance))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the AlmaAttendance in the database
        List<AlmaAttendance> almaAttendanceList = almaAttendanceRepository.findAll().collectList().block();
        assertThat(almaAttendanceList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamAlmaAttendance() throws Exception {
        int databaseSizeBeforeUpdate = almaAttendanceRepository.findAll().collectList().block().size();
        almaAttendance.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(almaAttendance))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the AlmaAttendance in the database
        List<AlmaAttendance> almaAttendanceList = almaAttendanceRepository.findAll().collectList().block();
        assertThat(almaAttendanceList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateAlmaAttendanceWithPatch() throws Exception {
        // Initialize the database
        almaAttendanceRepository.save(almaAttendance).block();

        int databaseSizeBeforeUpdate = almaAttendanceRepository.findAll().collectList().block().size();

        // Update the almaAttendance using partial update
        AlmaAttendance partialUpdatedAlmaAttendance = new AlmaAttendance();
        partialUpdatedAlmaAttendance.setId(almaAttendance.getId());

        partialUpdatedAlmaAttendance.permiso(UPDATED_PERMISO).asistio(UPDATED_ASISTIO);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedAlmaAttendance.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedAlmaAttendance))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the AlmaAttendance in the database
        List<AlmaAttendance> almaAttendanceList = almaAttendanceRepository.findAll().collectList().block();
        assertThat(almaAttendanceList).hasSize(databaseSizeBeforeUpdate);
        AlmaAttendance testAlmaAttendance = almaAttendanceList.get(almaAttendanceList.size() - 1);
        assertThat(testAlmaAttendance.getPermiso()).isEqualTo(UPDATED_PERMISO);
        assertThat(testAlmaAttendance.getAsistio()).isEqualTo(UPDATED_ASISTIO);
        assertThat(testAlmaAttendance.getPrivilegio()).isEqualTo(DEFAULT_PRIVILEGIO);
    }

    @Test
    void fullUpdateAlmaAttendanceWithPatch() throws Exception {
        // Initialize the database
        almaAttendanceRepository.save(almaAttendance).block();

        int databaseSizeBeforeUpdate = almaAttendanceRepository.findAll().collectList().block().size();

        // Update the almaAttendance using partial update
        AlmaAttendance partialUpdatedAlmaAttendance = new AlmaAttendance();
        partialUpdatedAlmaAttendance.setId(almaAttendance.getId());

        partialUpdatedAlmaAttendance.permiso(UPDATED_PERMISO).asistio(UPDATED_ASISTIO).privilegio(UPDATED_PRIVILEGIO);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedAlmaAttendance.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedAlmaAttendance))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the AlmaAttendance in the database
        List<AlmaAttendance> almaAttendanceList = almaAttendanceRepository.findAll().collectList().block();
        assertThat(almaAttendanceList).hasSize(databaseSizeBeforeUpdate);
        AlmaAttendance testAlmaAttendance = almaAttendanceList.get(almaAttendanceList.size() - 1);
        assertThat(testAlmaAttendance.getPermiso()).isEqualTo(UPDATED_PERMISO);
        assertThat(testAlmaAttendance.getAsistio()).isEqualTo(UPDATED_ASISTIO);
        assertThat(testAlmaAttendance.getPrivilegio()).isEqualTo(UPDATED_PRIVILEGIO);
    }

    @Test
    void patchNonExistingAlmaAttendance() throws Exception {
        int databaseSizeBeforeUpdate = almaAttendanceRepository.findAll().collectList().block().size();
        almaAttendance.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, almaAttendance.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(almaAttendance))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the AlmaAttendance in the database
        List<AlmaAttendance> almaAttendanceList = almaAttendanceRepository.findAll().collectList().block();
        assertThat(almaAttendanceList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchAlmaAttendance() throws Exception {
        int databaseSizeBeforeUpdate = almaAttendanceRepository.findAll().collectList().block().size();
        almaAttendance.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(almaAttendance))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the AlmaAttendance in the database
        List<AlmaAttendance> almaAttendanceList = almaAttendanceRepository.findAll().collectList().block();
        assertThat(almaAttendanceList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamAlmaAttendance() throws Exception {
        int databaseSizeBeforeUpdate = almaAttendanceRepository.findAll().collectList().block().size();
        almaAttendance.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(almaAttendance))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the AlmaAttendance in the database
        List<AlmaAttendance> almaAttendanceList = almaAttendanceRepository.findAll().collectList().block();
        assertThat(almaAttendanceList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteAlmaAttendance() {
        // Initialize the database
        almaAttendanceRepository.save(almaAttendance).block();

        int databaseSizeBeforeDelete = almaAttendanceRepository.findAll().collectList().block().size();

        // Delete the almaAttendance
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, almaAttendance.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        List<AlmaAttendance> almaAttendanceList = almaAttendanceRepository.findAll().collectList().block();
        assertThat(almaAttendanceList).hasSize(databaseSizeBeforeDelete - 1);
    }
}
