package com.chrisgeek.jac.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;

import com.chrisgeek.jac.IntegrationTest;
import com.chrisgeek.jac.domain.MeetingMaster;
import com.chrisgeek.jac.repository.EntityManager;
import com.chrisgeek.jac.repository.MeetingMasterRepository;
import java.time.LocalDate;
import java.time.ZoneId;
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
import org.springframework.util.Base64Utils;

/**
 * Integration tests for the {@link MeetingMasterResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class MeetingMasterResourceIT {

    private static final LocalDate DEFAULT_DATEMEETING = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATEMEETING = LocalDate.now(ZoneId.systemDefault());

    private static final Double DEFAULT_OFRENDA = 1D;
    private static final Double UPDATED_OFRENDA = 2D;

    private static final Boolean DEFAULT_VISITACOR = false;
    private static final Boolean UPDATED_VISITACOR = true;

    private static final Boolean DEFAULT_VISITATU = false;
    private static final Boolean UPDATED_VISITATU = true;

    private static final Boolean DEFAULT_REALIZADA = false;
    private static final Boolean UPDATED_REALIZADA = true;

    private static final String DEFAULT_NOTE = "AAAAAAAAAA";
    private static final String UPDATED_NOTE = "BBBBBBBBBB";

    private static final String DEFAULT_DONEBY = "AAAAAAAAAA";
    private static final String UPDATED_DONEBY = "BBBBBBBBBB";

    private static final byte[] DEFAULT_FOTO = TestUtil.createByteArray(1, "0");
    private static final byte[] UPDATED_FOTO = TestUtil.createByteArray(1, "1");
    private static final String DEFAULT_FOTO_CONTENT_TYPE = "image/jpg";
    private static final String UPDATED_FOTO_CONTENT_TYPE = "image/png";

    private static final Boolean DEFAULT_EVENTO = false;
    private static final Boolean UPDATED_EVENTO = true;

    private static final String DEFAULT_TEMA = "AAAAAAAAAA";
    private static final String UPDATED_TEMA = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/meeting-masters";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private MeetingMasterRepository meetingMasterRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private MeetingMaster meetingMaster;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static MeetingMaster createEntity(EntityManager em) {
        MeetingMaster meetingMaster = new MeetingMaster()
            .datemeeting(DEFAULT_DATEMEETING)
            .ofrenda(DEFAULT_OFRENDA)
            .visitacor(DEFAULT_VISITACOR)
            .visitatu(DEFAULT_VISITATU)
            .realizada(DEFAULT_REALIZADA)
            .note(DEFAULT_NOTE)
            .doneby(DEFAULT_DONEBY)
            .foto(DEFAULT_FOTO)
            .fotoContentType(DEFAULT_FOTO_CONTENT_TYPE)
            .evento(DEFAULT_EVENTO)
            .tema(DEFAULT_TEMA);
        return meetingMaster;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static MeetingMaster createUpdatedEntity(EntityManager em) {
        MeetingMaster meetingMaster = new MeetingMaster()
            .datemeeting(UPDATED_DATEMEETING)
            .ofrenda(UPDATED_OFRENDA)
            .visitacor(UPDATED_VISITACOR)
            .visitatu(UPDATED_VISITATU)
            .realizada(UPDATED_REALIZADA)
            .note(UPDATED_NOTE)
            .doneby(UPDATED_DONEBY)
            .foto(UPDATED_FOTO)
            .fotoContentType(UPDATED_FOTO_CONTENT_TYPE)
            .evento(UPDATED_EVENTO)
            .tema(UPDATED_TEMA);
        return meetingMaster;
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(MeetingMaster.class).block();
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
        meetingMaster = createEntity(em);
    }

    @Test
    void createMeetingMaster() throws Exception {
        int databaseSizeBeforeCreate = meetingMasterRepository.findAll().collectList().block().size();
        // Create the MeetingMaster
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(meetingMaster))
            .exchange()
            .expectStatus()
            .isCreated();

        // Validate the MeetingMaster in the database
        List<MeetingMaster> meetingMasterList = meetingMasterRepository.findAll().collectList().block();
        assertThat(meetingMasterList).hasSize(databaseSizeBeforeCreate + 1);
        MeetingMaster testMeetingMaster = meetingMasterList.get(meetingMasterList.size() - 1);
        assertThat(testMeetingMaster.getDatemeeting()).isEqualTo(DEFAULT_DATEMEETING);
        assertThat(testMeetingMaster.getOfrenda()).isEqualTo(DEFAULT_OFRENDA);
        assertThat(testMeetingMaster.getVisitacor()).isEqualTo(DEFAULT_VISITACOR);
        assertThat(testMeetingMaster.getVisitatu()).isEqualTo(DEFAULT_VISITATU);
        assertThat(testMeetingMaster.getRealizada()).isEqualTo(DEFAULT_REALIZADA);
        assertThat(testMeetingMaster.getNote()).isEqualTo(DEFAULT_NOTE);
        assertThat(testMeetingMaster.getDoneby()).isEqualTo(DEFAULT_DONEBY);
        assertThat(testMeetingMaster.getFoto()).isEqualTo(DEFAULT_FOTO);
        assertThat(testMeetingMaster.getFotoContentType()).isEqualTo(DEFAULT_FOTO_CONTENT_TYPE);
        assertThat(testMeetingMaster.getEvento()).isEqualTo(DEFAULT_EVENTO);
        assertThat(testMeetingMaster.getTema()).isEqualTo(DEFAULT_TEMA);
    }

    @Test
    void createMeetingMasterWithExistingId() throws Exception {
        // Create the MeetingMaster with an existing ID
        meetingMaster.setId(1L);

        int databaseSizeBeforeCreate = meetingMasterRepository.findAll().collectList().block().size();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(meetingMaster))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the MeetingMaster in the database
        List<MeetingMaster> meetingMasterList = meetingMasterRepository.findAll().collectList().block();
        assertThat(meetingMasterList).hasSize(databaseSizeBeforeCreate);
    }

    @Test
    void checkDatemeetingIsRequired() throws Exception {
        int databaseSizeBeforeTest = meetingMasterRepository.findAll().collectList().block().size();
        // set the field null
        meetingMaster.setDatemeeting(null);

        // Create the MeetingMaster, which fails.

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(meetingMaster))
            .exchange()
            .expectStatus()
            .isBadRequest();

        List<MeetingMaster> meetingMasterList = meetingMasterRepository.findAll().collectList().block();
        assertThat(meetingMasterList).hasSize(databaseSizeBeforeTest);
    }

    @Test
    void getAllMeetingMasters() {
        // Initialize the database
        meetingMasterRepository.save(meetingMaster).block();

        // Get all the meetingMasterList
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
            .value(hasItem(meetingMaster.getId().intValue()))
            .jsonPath("$.[*].datemeeting")
            .value(hasItem(DEFAULT_DATEMEETING.toString()))
            .jsonPath("$.[*].ofrenda")
            .value(hasItem(DEFAULT_OFRENDA.doubleValue()))
            .jsonPath("$.[*].visitacor")
            .value(hasItem(DEFAULT_VISITACOR.booleanValue()))
            .jsonPath("$.[*].visitatu")
            .value(hasItem(DEFAULT_VISITATU.booleanValue()))
            .jsonPath("$.[*].realizada")
            .value(hasItem(DEFAULT_REALIZADA.booleanValue()))
            .jsonPath("$.[*].note")
            .value(hasItem(DEFAULT_NOTE))
            .jsonPath("$.[*].doneby")
            .value(hasItem(DEFAULT_DONEBY))
            .jsonPath("$.[*].fotoContentType")
            .value(hasItem(DEFAULT_FOTO_CONTENT_TYPE))
            .jsonPath("$.[*].foto")
            .value(hasItem(Base64Utils.encodeToString(DEFAULT_FOTO)))
            .jsonPath("$.[*].evento")
            .value(hasItem(DEFAULT_EVENTO.booleanValue()))
            .jsonPath("$.[*].tema")
            .value(hasItem(DEFAULT_TEMA));
    }

    @Test
    void getMeetingMaster() {
        // Initialize the database
        meetingMasterRepository.save(meetingMaster).block();

        // Get the meetingMaster
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, meetingMaster.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(meetingMaster.getId().intValue()))
            .jsonPath("$.datemeeting")
            .value(is(DEFAULT_DATEMEETING.toString()))
            .jsonPath("$.ofrenda")
            .value(is(DEFAULT_OFRENDA.doubleValue()))
            .jsonPath("$.visitacor")
            .value(is(DEFAULT_VISITACOR.booleanValue()))
            .jsonPath("$.visitatu")
            .value(is(DEFAULT_VISITATU.booleanValue()))
            .jsonPath("$.realizada")
            .value(is(DEFAULT_REALIZADA.booleanValue()))
            .jsonPath("$.note")
            .value(is(DEFAULT_NOTE))
            .jsonPath("$.doneby")
            .value(is(DEFAULT_DONEBY))
            .jsonPath("$.fotoContentType")
            .value(is(DEFAULT_FOTO_CONTENT_TYPE))
            .jsonPath("$.foto")
            .value(is(Base64Utils.encodeToString(DEFAULT_FOTO)))
            .jsonPath("$.evento")
            .value(is(DEFAULT_EVENTO.booleanValue()))
            .jsonPath("$.tema")
            .value(is(DEFAULT_TEMA));
    }

    @Test
    void getNonExistingMeetingMaster() {
        // Get the meetingMaster
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingMeetingMaster() throws Exception {
        // Initialize the database
        meetingMasterRepository.save(meetingMaster).block();

        int databaseSizeBeforeUpdate = meetingMasterRepository.findAll().collectList().block().size();

        // Update the meetingMaster
        MeetingMaster updatedMeetingMaster = meetingMasterRepository.findById(meetingMaster.getId()).block();
        updatedMeetingMaster
            .datemeeting(UPDATED_DATEMEETING)
            .ofrenda(UPDATED_OFRENDA)
            .visitacor(UPDATED_VISITACOR)
            .visitatu(UPDATED_VISITATU)
            .realizada(UPDATED_REALIZADA)
            .note(UPDATED_NOTE)
            .doneby(UPDATED_DONEBY)
            .foto(UPDATED_FOTO)
            .fotoContentType(UPDATED_FOTO_CONTENT_TYPE)
            .evento(UPDATED_EVENTO)
            .tema(UPDATED_TEMA);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, updatedMeetingMaster.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(updatedMeetingMaster))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the MeetingMaster in the database
        List<MeetingMaster> meetingMasterList = meetingMasterRepository.findAll().collectList().block();
        assertThat(meetingMasterList).hasSize(databaseSizeBeforeUpdate);
        MeetingMaster testMeetingMaster = meetingMasterList.get(meetingMasterList.size() - 1);
        assertThat(testMeetingMaster.getDatemeeting()).isEqualTo(UPDATED_DATEMEETING);
        assertThat(testMeetingMaster.getOfrenda()).isEqualTo(UPDATED_OFRENDA);
        assertThat(testMeetingMaster.getVisitacor()).isEqualTo(UPDATED_VISITACOR);
        assertThat(testMeetingMaster.getVisitatu()).isEqualTo(UPDATED_VISITATU);
        assertThat(testMeetingMaster.getRealizada()).isEqualTo(UPDATED_REALIZADA);
        assertThat(testMeetingMaster.getNote()).isEqualTo(UPDATED_NOTE);
        assertThat(testMeetingMaster.getDoneby()).isEqualTo(UPDATED_DONEBY);
        assertThat(testMeetingMaster.getFoto()).isEqualTo(UPDATED_FOTO);
        assertThat(testMeetingMaster.getFotoContentType()).isEqualTo(UPDATED_FOTO_CONTENT_TYPE);
        assertThat(testMeetingMaster.getEvento()).isEqualTo(UPDATED_EVENTO);
        assertThat(testMeetingMaster.getTema()).isEqualTo(UPDATED_TEMA);
    }

    @Test
    void putNonExistingMeetingMaster() throws Exception {
        int databaseSizeBeforeUpdate = meetingMasterRepository.findAll().collectList().block().size();
        meetingMaster.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, meetingMaster.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(meetingMaster))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the MeetingMaster in the database
        List<MeetingMaster> meetingMasterList = meetingMasterRepository.findAll().collectList().block();
        assertThat(meetingMasterList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchMeetingMaster() throws Exception {
        int databaseSizeBeforeUpdate = meetingMasterRepository.findAll().collectList().block().size();
        meetingMaster.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(meetingMaster))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the MeetingMaster in the database
        List<MeetingMaster> meetingMasterList = meetingMasterRepository.findAll().collectList().block();
        assertThat(meetingMasterList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamMeetingMaster() throws Exception {
        int databaseSizeBeforeUpdate = meetingMasterRepository.findAll().collectList().block().size();
        meetingMaster.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(meetingMaster))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the MeetingMaster in the database
        List<MeetingMaster> meetingMasterList = meetingMasterRepository.findAll().collectList().block();
        assertThat(meetingMasterList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateMeetingMasterWithPatch() throws Exception {
        // Initialize the database
        meetingMasterRepository.save(meetingMaster).block();

        int databaseSizeBeforeUpdate = meetingMasterRepository.findAll().collectList().block().size();

        // Update the meetingMaster using partial update
        MeetingMaster partialUpdatedMeetingMaster = new MeetingMaster();
        partialUpdatedMeetingMaster.setId(meetingMaster.getId());

        partialUpdatedMeetingMaster
            .ofrenda(UPDATED_OFRENDA)
            .visitacor(UPDATED_VISITACOR)
            .realizada(UPDATED_REALIZADA)
            .note(UPDATED_NOTE)
            .tema(UPDATED_TEMA);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedMeetingMaster.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedMeetingMaster))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the MeetingMaster in the database
        List<MeetingMaster> meetingMasterList = meetingMasterRepository.findAll().collectList().block();
        assertThat(meetingMasterList).hasSize(databaseSizeBeforeUpdate);
        MeetingMaster testMeetingMaster = meetingMasterList.get(meetingMasterList.size() - 1);
        assertThat(testMeetingMaster.getDatemeeting()).isEqualTo(DEFAULT_DATEMEETING);
        assertThat(testMeetingMaster.getOfrenda()).isEqualTo(UPDATED_OFRENDA);
        assertThat(testMeetingMaster.getVisitacor()).isEqualTo(UPDATED_VISITACOR);
        assertThat(testMeetingMaster.getVisitatu()).isEqualTo(DEFAULT_VISITATU);
        assertThat(testMeetingMaster.getRealizada()).isEqualTo(UPDATED_REALIZADA);
        assertThat(testMeetingMaster.getNote()).isEqualTo(UPDATED_NOTE);
        assertThat(testMeetingMaster.getDoneby()).isEqualTo(DEFAULT_DONEBY);
        assertThat(testMeetingMaster.getFoto()).isEqualTo(DEFAULT_FOTO);
        assertThat(testMeetingMaster.getFotoContentType()).isEqualTo(DEFAULT_FOTO_CONTENT_TYPE);
        assertThat(testMeetingMaster.getEvento()).isEqualTo(DEFAULT_EVENTO);
        assertThat(testMeetingMaster.getTema()).isEqualTo(UPDATED_TEMA);
    }

    @Test
    void fullUpdateMeetingMasterWithPatch() throws Exception {
        // Initialize the database
        meetingMasterRepository.save(meetingMaster).block();

        int databaseSizeBeforeUpdate = meetingMasterRepository.findAll().collectList().block().size();

        // Update the meetingMaster using partial update
        MeetingMaster partialUpdatedMeetingMaster = new MeetingMaster();
        partialUpdatedMeetingMaster.setId(meetingMaster.getId());

        partialUpdatedMeetingMaster
            .datemeeting(UPDATED_DATEMEETING)
            .ofrenda(UPDATED_OFRENDA)
            .visitacor(UPDATED_VISITACOR)
            .visitatu(UPDATED_VISITATU)
            .realizada(UPDATED_REALIZADA)
            .note(UPDATED_NOTE)
            .doneby(UPDATED_DONEBY)
            .foto(UPDATED_FOTO)
            .fotoContentType(UPDATED_FOTO_CONTENT_TYPE)
            .evento(UPDATED_EVENTO)
            .tema(UPDATED_TEMA);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedMeetingMaster.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedMeetingMaster))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the MeetingMaster in the database
        List<MeetingMaster> meetingMasterList = meetingMasterRepository.findAll().collectList().block();
        assertThat(meetingMasterList).hasSize(databaseSizeBeforeUpdate);
        MeetingMaster testMeetingMaster = meetingMasterList.get(meetingMasterList.size() - 1);
        assertThat(testMeetingMaster.getDatemeeting()).isEqualTo(UPDATED_DATEMEETING);
        assertThat(testMeetingMaster.getOfrenda()).isEqualTo(UPDATED_OFRENDA);
        assertThat(testMeetingMaster.getVisitacor()).isEqualTo(UPDATED_VISITACOR);
        assertThat(testMeetingMaster.getVisitatu()).isEqualTo(UPDATED_VISITATU);
        assertThat(testMeetingMaster.getRealizada()).isEqualTo(UPDATED_REALIZADA);
        assertThat(testMeetingMaster.getNote()).isEqualTo(UPDATED_NOTE);
        assertThat(testMeetingMaster.getDoneby()).isEqualTo(UPDATED_DONEBY);
        assertThat(testMeetingMaster.getFoto()).isEqualTo(UPDATED_FOTO);
        assertThat(testMeetingMaster.getFotoContentType()).isEqualTo(UPDATED_FOTO_CONTENT_TYPE);
        assertThat(testMeetingMaster.getEvento()).isEqualTo(UPDATED_EVENTO);
        assertThat(testMeetingMaster.getTema()).isEqualTo(UPDATED_TEMA);
    }

    @Test
    void patchNonExistingMeetingMaster() throws Exception {
        int databaseSizeBeforeUpdate = meetingMasterRepository.findAll().collectList().block().size();
        meetingMaster.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, meetingMaster.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(meetingMaster))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the MeetingMaster in the database
        List<MeetingMaster> meetingMasterList = meetingMasterRepository.findAll().collectList().block();
        assertThat(meetingMasterList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchMeetingMaster() throws Exception {
        int databaseSizeBeforeUpdate = meetingMasterRepository.findAll().collectList().block().size();
        meetingMaster.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(meetingMaster))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the MeetingMaster in the database
        List<MeetingMaster> meetingMasterList = meetingMasterRepository.findAll().collectList().block();
        assertThat(meetingMasterList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamMeetingMaster() throws Exception {
        int databaseSizeBeforeUpdate = meetingMasterRepository.findAll().collectList().block().size();
        meetingMaster.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(meetingMaster))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the MeetingMaster in the database
        List<MeetingMaster> meetingMasterList = meetingMasterRepository.findAll().collectList().block();
        assertThat(meetingMasterList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteMeetingMaster() {
        // Initialize the database
        meetingMasterRepository.save(meetingMaster).block();

        int databaseSizeBeforeDelete = meetingMasterRepository.findAll().collectList().block().size();

        // Delete the meetingMaster
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, meetingMaster.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        List<MeetingMaster> meetingMasterList = meetingMasterRepository.findAll().collectList().block();
        assertThat(meetingMasterList).hasSize(databaseSizeBeforeDelete - 1);
    }
}
