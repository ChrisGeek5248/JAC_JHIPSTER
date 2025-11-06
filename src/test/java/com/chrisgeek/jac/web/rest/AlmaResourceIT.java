package com.chrisgeek.jac.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;

import com.chrisgeek.jac.IntegrationTest;
import com.chrisgeek.jac.domain.Alma;
import com.chrisgeek.jac.repository.AlmaRepository;
import com.chrisgeek.jac.repository.EntityManager;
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
 * Integration tests for the {@link AlmaResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class AlmaResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_EMAIL = "BBBBBBBBBB";

    private static final String DEFAULT_PHONE = "AAAAAAAAAA";
    private static final String UPDATED_PHONE = "BBBBBBBBBB";

    private static final String DEFAULT_DEPARTMENT = "AAAAAAAAAA";
    private static final String UPDATED_DEPARTMENT = "BBBBBBBBBB";

    private static final String DEFAULT_MUNICIPALITY = "AAAAAAAAAA";
    private static final String UPDATED_MUNICIPALITY = "BBBBBBBBBB";

    private static final String DEFAULT_COLONY = "AAAAAAAAAA";
    private static final String UPDATED_COLONY = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final byte[] DEFAULT_FOTO = TestUtil.createByteArray(1, "0");
    private static final byte[] UPDATED_FOTO = TestUtil.createByteArray(1, "1");
    private static final String DEFAULT_FOTO_CONTENT_TYPE = "image/jpg";
    private static final String UPDATED_FOTO_CONTENT_TYPE = "image/png";

    private static final String DEFAULT_BLOBFORMAT = "AAAAAAAAAA";
    private static final String UPDATED_BLOBFORMAT = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_DATEBIRTH = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATEBIRTH = LocalDate.now(ZoneId.systemDefault());

    private static final String DEFAULT_SOCIAL = "AAAAAAAAAA";
    private static final String UPDATED_SOCIAL = "BBBBBBBBBB";

    private static final String DEFAULT_DOCUMENT = "AAAAAAAAAA";
    private static final String UPDATED_DOCUMENT = "BBBBBBBBBB";

    private static final String DEFAULT_OCUPATION = "AAAAAAAAAA";
    private static final String UPDATED_OCUPATION = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_MEMBER_SINCE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_MEMBER_SINCE = LocalDate.now(ZoneId.systemDefault());

    private static final String ENTITY_API_URL = "/api/almas";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private AlmaRepository almaRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private Alma alma;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Alma createEntity(EntityManager em) {
        Alma alma = new Alma()
            .name(DEFAULT_NAME)
            .email(DEFAULT_EMAIL)
            .phone(DEFAULT_PHONE)
            .department(DEFAULT_DEPARTMENT)
            .municipality(DEFAULT_MUNICIPALITY)
            .colony(DEFAULT_COLONY)
            .description(DEFAULT_DESCRIPTION)
            .foto(DEFAULT_FOTO)
            .fotoContentType(DEFAULT_FOTO_CONTENT_TYPE)
            .blobformat(DEFAULT_BLOBFORMAT)
            .datebirth(DEFAULT_DATEBIRTH)
            .social(DEFAULT_SOCIAL)
            .document(DEFAULT_DOCUMENT)
            .ocupation(DEFAULT_OCUPATION)
            .memberSince(DEFAULT_MEMBER_SINCE);
        return alma;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Alma createUpdatedEntity(EntityManager em) {
        Alma alma = new Alma()
            .name(UPDATED_NAME)
            .email(UPDATED_EMAIL)
            .phone(UPDATED_PHONE)
            .department(UPDATED_DEPARTMENT)
            .municipality(UPDATED_MUNICIPALITY)
            .colony(UPDATED_COLONY)
            .description(UPDATED_DESCRIPTION)
            .foto(UPDATED_FOTO)
            .fotoContentType(UPDATED_FOTO_CONTENT_TYPE)
            .blobformat(UPDATED_BLOBFORMAT)
            .datebirth(UPDATED_DATEBIRTH)
            .social(UPDATED_SOCIAL)
            .document(UPDATED_DOCUMENT)
            .ocupation(UPDATED_OCUPATION)
            .memberSince(UPDATED_MEMBER_SINCE);
        return alma;
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(Alma.class).block();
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
        alma = createEntity(em);
    }

    @Test
    void createAlma() throws Exception {
        int databaseSizeBeforeCreate = almaRepository.findAll().collectList().block().size();
        // Create the Alma
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(alma))
            .exchange()
            .expectStatus()
            .isCreated();

        // Validate the Alma in the database
        List<Alma> almaList = almaRepository.findAll().collectList().block();
        assertThat(almaList).hasSize(databaseSizeBeforeCreate + 1);
        Alma testAlma = almaList.get(almaList.size() - 1);
        assertThat(testAlma.getName()).isEqualTo(DEFAULT_NAME);
        assertThat(testAlma.getEmail()).isEqualTo(DEFAULT_EMAIL);
        assertThat(testAlma.getPhone()).isEqualTo(DEFAULT_PHONE);
        assertThat(testAlma.getDepartment()).isEqualTo(DEFAULT_DEPARTMENT);
        assertThat(testAlma.getMunicipality()).isEqualTo(DEFAULT_MUNICIPALITY);
        assertThat(testAlma.getColony()).isEqualTo(DEFAULT_COLONY);
        assertThat(testAlma.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testAlma.getFoto()).isEqualTo(DEFAULT_FOTO);
        assertThat(testAlma.getFotoContentType()).isEqualTo(DEFAULT_FOTO_CONTENT_TYPE);
        assertThat(testAlma.getBlobformat()).isEqualTo(DEFAULT_BLOBFORMAT);
        assertThat(testAlma.getDatebirth()).isEqualTo(DEFAULT_DATEBIRTH);
        assertThat(testAlma.getSocial()).isEqualTo(DEFAULT_SOCIAL);
        assertThat(testAlma.getDocument()).isEqualTo(DEFAULT_DOCUMENT);
        assertThat(testAlma.getOcupation()).isEqualTo(DEFAULT_OCUPATION);
        assertThat(testAlma.getMemberSince()).isEqualTo(DEFAULT_MEMBER_SINCE);
    }

    @Test
    void createAlmaWithExistingId() throws Exception {
        // Create the Alma with an existing ID
        alma.setId(1L);

        int databaseSizeBeforeCreate = almaRepository.findAll().collectList().block().size();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(alma))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Alma in the database
        List<Alma> almaList = almaRepository.findAll().collectList().block();
        assertThat(almaList).hasSize(databaseSizeBeforeCreate);
    }

    @Test
    void checkNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = almaRepository.findAll().collectList().block().size();
        // set the field null
        alma.setName(null);

        // Create the Alma, which fails.

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(alma))
            .exchange()
            .expectStatus()
            .isBadRequest();

        List<Alma> almaList = almaRepository.findAll().collectList().block();
        assertThat(almaList).hasSize(databaseSizeBeforeTest);
    }

    @Test
    void getAllAlmas() {
        // Initialize the database
        almaRepository.save(alma).block();

        // Get all the almaList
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
            .value(hasItem(alma.getId().intValue()))
            .jsonPath("$.[*].name")
            .value(hasItem(DEFAULT_NAME))
            .jsonPath("$.[*].email")
            .value(hasItem(DEFAULT_EMAIL))
            .jsonPath("$.[*].phone")
            .value(hasItem(DEFAULT_PHONE))
            .jsonPath("$.[*].department")
            .value(hasItem(DEFAULT_DEPARTMENT))
            .jsonPath("$.[*].municipality")
            .value(hasItem(DEFAULT_MUNICIPALITY))
            .jsonPath("$.[*].colony")
            .value(hasItem(DEFAULT_COLONY))
            .jsonPath("$.[*].description")
            .value(hasItem(DEFAULT_DESCRIPTION))
            .jsonPath("$.[*].fotoContentType")
            .value(hasItem(DEFAULT_FOTO_CONTENT_TYPE))
            .jsonPath("$.[*].foto")
            .value(hasItem(Base64Utils.encodeToString(DEFAULT_FOTO)))
            .jsonPath("$.[*].blobformat")
            .value(hasItem(DEFAULT_BLOBFORMAT))
            .jsonPath("$.[*].datebirth")
            .value(hasItem(DEFAULT_DATEBIRTH.toString()))
            .jsonPath("$.[*].social")
            .value(hasItem(DEFAULT_SOCIAL))
            .jsonPath("$.[*].document")
            .value(hasItem(DEFAULT_DOCUMENT))
            .jsonPath("$.[*].ocupation")
            .value(hasItem(DEFAULT_OCUPATION))
            .jsonPath("$.[*].memberSince")
            .value(hasItem(DEFAULT_MEMBER_SINCE.toString()));
    }

    @Test
    void getAlma() {
        // Initialize the database
        almaRepository.save(alma).block();

        // Get the alma
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, alma.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(alma.getId().intValue()))
            .jsonPath("$.name")
            .value(is(DEFAULT_NAME))
            .jsonPath("$.email")
            .value(is(DEFAULT_EMAIL))
            .jsonPath("$.phone")
            .value(is(DEFAULT_PHONE))
            .jsonPath("$.department")
            .value(is(DEFAULT_DEPARTMENT))
            .jsonPath("$.municipality")
            .value(is(DEFAULT_MUNICIPALITY))
            .jsonPath("$.colony")
            .value(is(DEFAULT_COLONY))
            .jsonPath("$.description")
            .value(is(DEFAULT_DESCRIPTION))
            .jsonPath("$.fotoContentType")
            .value(is(DEFAULT_FOTO_CONTENT_TYPE))
            .jsonPath("$.foto")
            .value(is(Base64Utils.encodeToString(DEFAULT_FOTO)))
            .jsonPath("$.blobformat")
            .value(is(DEFAULT_BLOBFORMAT))
            .jsonPath("$.datebirth")
            .value(is(DEFAULT_DATEBIRTH.toString()))
            .jsonPath("$.social")
            .value(is(DEFAULT_SOCIAL))
            .jsonPath("$.document")
            .value(is(DEFAULT_DOCUMENT))
            .jsonPath("$.ocupation")
            .value(is(DEFAULT_OCUPATION))
            .jsonPath("$.memberSince")
            .value(is(DEFAULT_MEMBER_SINCE.toString()));
    }

    @Test
    void getNonExistingAlma() {
        // Get the alma
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingAlma() throws Exception {
        // Initialize the database
        almaRepository.save(alma).block();

        int databaseSizeBeforeUpdate = almaRepository.findAll().collectList().block().size();

        // Update the alma
        Alma updatedAlma = almaRepository.findById(alma.getId()).block();
        updatedAlma
            .name(UPDATED_NAME)
            .email(UPDATED_EMAIL)
            .phone(UPDATED_PHONE)
            .department(UPDATED_DEPARTMENT)
            .municipality(UPDATED_MUNICIPALITY)
            .colony(UPDATED_COLONY)
            .description(UPDATED_DESCRIPTION)
            .foto(UPDATED_FOTO)
            .fotoContentType(UPDATED_FOTO_CONTENT_TYPE)
            .blobformat(UPDATED_BLOBFORMAT)
            .datebirth(UPDATED_DATEBIRTH)
            .social(UPDATED_SOCIAL)
            .document(UPDATED_DOCUMENT)
            .ocupation(UPDATED_OCUPATION)
            .memberSince(UPDATED_MEMBER_SINCE);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, updatedAlma.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(updatedAlma))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Alma in the database
        List<Alma> almaList = almaRepository.findAll().collectList().block();
        assertThat(almaList).hasSize(databaseSizeBeforeUpdate);
        Alma testAlma = almaList.get(almaList.size() - 1);
        assertThat(testAlma.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testAlma.getEmail()).isEqualTo(UPDATED_EMAIL);
        assertThat(testAlma.getPhone()).isEqualTo(UPDATED_PHONE);
        assertThat(testAlma.getDepartment()).isEqualTo(UPDATED_DEPARTMENT);
        assertThat(testAlma.getMunicipality()).isEqualTo(UPDATED_MUNICIPALITY);
        assertThat(testAlma.getColony()).isEqualTo(UPDATED_COLONY);
        assertThat(testAlma.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testAlma.getFoto()).isEqualTo(UPDATED_FOTO);
        assertThat(testAlma.getFotoContentType()).isEqualTo(UPDATED_FOTO_CONTENT_TYPE);
        assertThat(testAlma.getBlobformat()).isEqualTo(UPDATED_BLOBFORMAT);
        assertThat(testAlma.getDatebirth()).isEqualTo(UPDATED_DATEBIRTH);
        assertThat(testAlma.getSocial()).isEqualTo(UPDATED_SOCIAL);
        assertThat(testAlma.getDocument()).isEqualTo(UPDATED_DOCUMENT);
        assertThat(testAlma.getOcupation()).isEqualTo(UPDATED_OCUPATION);
        assertThat(testAlma.getMemberSince()).isEqualTo(UPDATED_MEMBER_SINCE);
    }

    @Test
    void putNonExistingAlma() throws Exception {
        int databaseSizeBeforeUpdate = almaRepository.findAll().collectList().block().size();
        alma.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, alma.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(alma))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Alma in the database
        List<Alma> almaList = almaRepository.findAll().collectList().block();
        assertThat(almaList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchAlma() throws Exception {
        int databaseSizeBeforeUpdate = almaRepository.findAll().collectList().block().size();
        alma.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(alma))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Alma in the database
        List<Alma> almaList = almaRepository.findAll().collectList().block();
        assertThat(almaList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamAlma() throws Exception {
        int databaseSizeBeforeUpdate = almaRepository.findAll().collectList().block().size();
        alma.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(alma))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Alma in the database
        List<Alma> almaList = almaRepository.findAll().collectList().block();
        assertThat(almaList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateAlmaWithPatch() throws Exception {
        // Initialize the database
        almaRepository.save(alma).block();

        int databaseSizeBeforeUpdate = almaRepository.findAll().collectList().block().size();

        // Update the alma using partial update
        Alma partialUpdatedAlma = new Alma();
        partialUpdatedAlma.setId(alma.getId());

        partialUpdatedAlma
            .name(UPDATED_NAME)
            .email(UPDATED_EMAIL)
            .department(UPDATED_DEPARTMENT)
            .blobformat(UPDATED_BLOBFORMAT)
            .datebirth(UPDATED_DATEBIRTH)
            .social(UPDATED_SOCIAL)
            .document(UPDATED_DOCUMENT);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedAlma.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedAlma))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Alma in the database
        List<Alma> almaList = almaRepository.findAll().collectList().block();
        assertThat(almaList).hasSize(databaseSizeBeforeUpdate);
        Alma testAlma = almaList.get(almaList.size() - 1);
        assertThat(testAlma.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testAlma.getEmail()).isEqualTo(UPDATED_EMAIL);
        assertThat(testAlma.getPhone()).isEqualTo(DEFAULT_PHONE);
        assertThat(testAlma.getDepartment()).isEqualTo(UPDATED_DEPARTMENT);
        assertThat(testAlma.getMunicipality()).isEqualTo(DEFAULT_MUNICIPALITY);
        assertThat(testAlma.getColony()).isEqualTo(DEFAULT_COLONY);
        assertThat(testAlma.getDescription()).isEqualTo(DEFAULT_DESCRIPTION);
        assertThat(testAlma.getFoto()).isEqualTo(DEFAULT_FOTO);
        assertThat(testAlma.getFotoContentType()).isEqualTo(DEFAULT_FOTO_CONTENT_TYPE);
        assertThat(testAlma.getBlobformat()).isEqualTo(UPDATED_BLOBFORMAT);
        assertThat(testAlma.getDatebirth()).isEqualTo(UPDATED_DATEBIRTH);
        assertThat(testAlma.getSocial()).isEqualTo(UPDATED_SOCIAL);
        assertThat(testAlma.getDocument()).isEqualTo(UPDATED_DOCUMENT);
        assertThat(testAlma.getOcupation()).isEqualTo(DEFAULT_OCUPATION);
        assertThat(testAlma.getMemberSince()).isEqualTo(DEFAULT_MEMBER_SINCE);
    }

    @Test
    void fullUpdateAlmaWithPatch() throws Exception {
        // Initialize the database
        almaRepository.save(alma).block();

        int databaseSizeBeforeUpdate = almaRepository.findAll().collectList().block().size();

        // Update the alma using partial update
        Alma partialUpdatedAlma = new Alma();
        partialUpdatedAlma.setId(alma.getId());

        partialUpdatedAlma
            .name(UPDATED_NAME)
            .email(UPDATED_EMAIL)
            .phone(UPDATED_PHONE)
            .department(UPDATED_DEPARTMENT)
            .municipality(UPDATED_MUNICIPALITY)
            .colony(UPDATED_COLONY)
            .description(UPDATED_DESCRIPTION)
            .foto(UPDATED_FOTO)
            .fotoContentType(UPDATED_FOTO_CONTENT_TYPE)
            .blobformat(UPDATED_BLOBFORMAT)
            .datebirth(UPDATED_DATEBIRTH)
            .social(UPDATED_SOCIAL)
            .document(UPDATED_DOCUMENT)
            .ocupation(UPDATED_OCUPATION)
            .memberSince(UPDATED_MEMBER_SINCE);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedAlma.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedAlma))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Alma in the database
        List<Alma> almaList = almaRepository.findAll().collectList().block();
        assertThat(almaList).hasSize(databaseSizeBeforeUpdate);
        Alma testAlma = almaList.get(almaList.size() - 1);
        assertThat(testAlma.getName()).isEqualTo(UPDATED_NAME);
        assertThat(testAlma.getEmail()).isEqualTo(UPDATED_EMAIL);
        assertThat(testAlma.getPhone()).isEqualTo(UPDATED_PHONE);
        assertThat(testAlma.getDepartment()).isEqualTo(UPDATED_DEPARTMENT);
        assertThat(testAlma.getMunicipality()).isEqualTo(UPDATED_MUNICIPALITY);
        assertThat(testAlma.getColony()).isEqualTo(UPDATED_COLONY);
        assertThat(testAlma.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(testAlma.getFoto()).isEqualTo(UPDATED_FOTO);
        assertThat(testAlma.getFotoContentType()).isEqualTo(UPDATED_FOTO_CONTENT_TYPE);
        assertThat(testAlma.getBlobformat()).isEqualTo(UPDATED_BLOBFORMAT);
        assertThat(testAlma.getDatebirth()).isEqualTo(UPDATED_DATEBIRTH);
        assertThat(testAlma.getSocial()).isEqualTo(UPDATED_SOCIAL);
        assertThat(testAlma.getDocument()).isEqualTo(UPDATED_DOCUMENT);
        assertThat(testAlma.getOcupation()).isEqualTo(UPDATED_OCUPATION);
        assertThat(testAlma.getMemberSince()).isEqualTo(UPDATED_MEMBER_SINCE);
    }

    @Test
    void patchNonExistingAlma() throws Exception {
        int databaseSizeBeforeUpdate = almaRepository.findAll().collectList().block().size();
        alma.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, alma.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(alma))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Alma in the database
        List<Alma> almaList = almaRepository.findAll().collectList().block();
        assertThat(almaList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchAlma() throws Exception {
        int databaseSizeBeforeUpdate = almaRepository.findAll().collectList().block().size();
        alma.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(alma))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Alma in the database
        List<Alma> almaList = almaRepository.findAll().collectList().block();
        assertThat(almaList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamAlma() throws Exception {
        int databaseSizeBeforeUpdate = almaRepository.findAll().collectList().block().size();
        alma.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(alma))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Alma in the database
        List<Alma> almaList = almaRepository.findAll().collectList().block();
        assertThat(almaList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteAlma() {
        // Initialize the database
        almaRepository.save(alma).block();

        int databaseSizeBeforeDelete = almaRepository.findAll().collectList().block().size();

        // Delete the alma
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, alma.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        List<Alma> almaList = almaRepository.findAll().collectList().block();
        assertThat(almaList).hasSize(databaseSizeBeforeDelete - 1);
    }
}
