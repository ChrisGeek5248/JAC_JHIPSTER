package com.chrisgeek.jac.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

import com.chrisgeek.jac.IntegrationTest;
import com.chrisgeek.jac.domain.Attendance;
import com.chrisgeek.jac.repository.AttendanceRepository;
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
 * Integration tests for the {@link AttendanceResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class AttendanceResourceIT {

    private static final Boolean DEFAULT_IS_NEW = false;
    private static final Boolean UPDATED_IS_NEW = true;

    private static final String ENTITY_API_URL = "/api/attendances";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Mock
    private AttendanceRepository attendanceRepositoryMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private Attendance attendance;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Attendance createEntity(EntityManager em) {
        Attendance attendance = new Attendance().isNew(DEFAULT_IS_NEW);
        return attendance;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Attendance createUpdatedEntity(EntityManager em) {
        Attendance attendance = new Attendance().isNew(UPDATED_IS_NEW);
        return attendance;
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(Attendance.class).block();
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
        attendance = createEntity(em);
    }

    @Test
    void createAttendance() throws Exception {
        int databaseSizeBeforeCreate = attendanceRepository.findAll().collectList().block().size();
        // Create the Attendance
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(attendance))
            .exchange()
            .expectStatus()
            .isCreated();

        // Validate the Attendance in the database
        List<Attendance> attendanceList = attendanceRepository.findAll().collectList().block();
        assertThat(attendanceList).hasSize(databaseSizeBeforeCreate + 1);
        Attendance testAttendance = attendanceList.get(attendanceList.size() - 1);
        assertThat(testAttendance.getIsNew()).isEqualTo(DEFAULT_IS_NEW);
    }

    @Test
    void createAttendanceWithExistingId() throws Exception {
        // Create the Attendance with an existing ID
        attendance.setId(1L);

        int databaseSizeBeforeCreate = attendanceRepository.findAll().collectList().block().size();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(attendance))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Attendance in the database
        List<Attendance> attendanceList = attendanceRepository.findAll().collectList().block();
        assertThat(attendanceList).hasSize(databaseSizeBeforeCreate);
    }

    @Test
    void getAllAttendances() {
        // Initialize the database
        attendanceRepository.save(attendance).block();

        // Get all the attendanceList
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
            .value(hasItem(attendance.getId().intValue()))
            .jsonPath("$.[*].isNew")
            .value(hasItem(DEFAULT_IS_NEW.booleanValue()));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAttendancesWithEagerRelationshipsIsEnabled() {
        when(attendanceRepositoryMock.findAllWithEagerRelationships(any())).thenReturn(Flux.empty());

        webTestClient.get().uri(ENTITY_API_URL + "?eagerload=true").exchange().expectStatus().isOk();

        verify(attendanceRepositoryMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAttendancesWithEagerRelationshipsIsNotEnabled() {
        when(attendanceRepositoryMock.findAllWithEagerRelationships(any())).thenReturn(Flux.empty());

        webTestClient.get().uri(ENTITY_API_URL + "?eagerload=false").exchange().expectStatus().isOk();
        verify(attendanceRepositoryMock, times(1)).findAllWithEagerRelationships(any());
    }

    @Test
    void getAttendance() {
        // Initialize the database
        attendanceRepository.save(attendance).block();

        // Get the attendance
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, attendance.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(attendance.getId().intValue()))
            .jsonPath("$.isNew")
            .value(is(DEFAULT_IS_NEW.booleanValue()));
    }

    @Test
    void getNonExistingAttendance() {
        // Get the attendance
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingAttendance() throws Exception {
        // Initialize the database
        attendanceRepository.save(attendance).block();

        int databaseSizeBeforeUpdate = attendanceRepository.findAll().collectList().block().size();

        // Update the attendance
        Attendance updatedAttendance = attendanceRepository.findById(attendance.getId()).block();
        updatedAttendance.isNew(UPDATED_IS_NEW);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, updatedAttendance.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(updatedAttendance))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Attendance in the database
        List<Attendance> attendanceList = attendanceRepository.findAll().collectList().block();
        assertThat(attendanceList).hasSize(databaseSizeBeforeUpdate);
        Attendance testAttendance = attendanceList.get(attendanceList.size() - 1);
        assertThat(testAttendance.getIsNew()).isEqualTo(UPDATED_IS_NEW);
    }

    @Test
    void putNonExistingAttendance() throws Exception {
        int databaseSizeBeforeUpdate = attendanceRepository.findAll().collectList().block().size();
        attendance.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, attendance.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(attendance))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Attendance in the database
        List<Attendance> attendanceList = attendanceRepository.findAll().collectList().block();
        assertThat(attendanceList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchAttendance() throws Exception {
        int databaseSizeBeforeUpdate = attendanceRepository.findAll().collectList().block().size();
        attendance.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(attendance))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Attendance in the database
        List<Attendance> attendanceList = attendanceRepository.findAll().collectList().block();
        assertThat(attendanceList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamAttendance() throws Exception {
        int databaseSizeBeforeUpdate = attendanceRepository.findAll().collectList().block().size();
        attendance.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(attendance))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Attendance in the database
        List<Attendance> attendanceList = attendanceRepository.findAll().collectList().block();
        assertThat(attendanceList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateAttendanceWithPatch() throws Exception {
        // Initialize the database
        attendanceRepository.save(attendance).block();

        int databaseSizeBeforeUpdate = attendanceRepository.findAll().collectList().block().size();

        // Update the attendance using partial update
        Attendance partialUpdatedAttendance = new Attendance();
        partialUpdatedAttendance.setId(attendance.getId());

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedAttendance.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedAttendance))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Attendance in the database
        List<Attendance> attendanceList = attendanceRepository.findAll().collectList().block();
        assertThat(attendanceList).hasSize(databaseSizeBeforeUpdate);
        Attendance testAttendance = attendanceList.get(attendanceList.size() - 1);
        assertThat(testAttendance.getIsNew()).isEqualTo(DEFAULT_IS_NEW);
    }

    @Test
    void fullUpdateAttendanceWithPatch() throws Exception {
        // Initialize the database
        attendanceRepository.save(attendance).block();

        int databaseSizeBeforeUpdate = attendanceRepository.findAll().collectList().block().size();

        // Update the attendance using partial update
        Attendance partialUpdatedAttendance = new Attendance();
        partialUpdatedAttendance.setId(attendance.getId());

        partialUpdatedAttendance.isNew(UPDATED_IS_NEW);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedAttendance.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedAttendance))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Attendance in the database
        List<Attendance> attendanceList = attendanceRepository.findAll().collectList().block();
        assertThat(attendanceList).hasSize(databaseSizeBeforeUpdate);
        Attendance testAttendance = attendanceList.get(attendanceList.size() - 1);
        assertThat(testAttendance.getIsNew()).isEqualTo(UPDATED_IS_NEW);
    }

    @Test
    void patchNonExistingAttendance() throws Exception {
        int databaseSizeBeforeUpdate = attendanceRepository.findAll().collectList().block().size();
        attendance.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, attendance.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(attendance))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Attendance in the database
        List<Attendance> attendanceList = attendanceRepository.findAll().collectList().block();
        assertThat(attendanceList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchAttendance() throws Exception {
        int databaseSizeBeforeUpdate = attendanceRepository.findAll().collectList().block().size();
        attendance.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(attendance))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Attendance in the database
        List<Attendance> attendanceList = attendanceRepository.findAll().collectList().block();
        assertThat(attendanceList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamAttendance() throws Exception {
        int databaseSizeBeforeUpdate = attendanceRepository.findAll().collectList().block().size();
        attendance.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(attendance))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Attendance in the database
        List<Attendance> attendanceList = attendanceRepository.findAll().collectList().block();
        assertThat(attendanceList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteAttendance() {
        // Initialize the database
        attendanceRepository.save(attendance).block();

        int databaseSizeBeforeDelete = attendanceRepository.findAll().collectList().block().size();

        // Delete the attendance
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, attendance.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        List<Attendance> attendanceList = attendanceRepository.findAll().collectList().block();
        assertThat(attendanceList).hasSize(databaseSizeBeforeDelete - 1);
    }
}
