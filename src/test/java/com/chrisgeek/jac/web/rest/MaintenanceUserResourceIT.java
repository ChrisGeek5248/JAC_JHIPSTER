package com.chrisgeek.jac.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;

import com.chrisgeek.jac.IntegrationTest;
import com.chrisgeek.jac.domain.MaintenanceUser;
import com.chrisgeek.jac.repository.EntityManager;
import com.chrisgeek.jac.repository.MaintenanceUserRepository;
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
 * Integration tests for the {@link MaintenanceUserResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class MaintenanceUserResourceIT {

    private static final String DEFAULT_LOGIN = "AAAAAAAAAA";
    private static final String UPDATED_LOGIN = "BBBBBBBBBB";

    private static final String DEFAULT_CODIGOCELUPAZ = "AAAAAAAAAA";
    private static final String UPDATED_CODIGOCELUPAZ = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/maintenance-users";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private MaintenanceUserRepository maintenanceUserRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private MaintenanceUser maintenanceUser;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static MaintenanceUser createEntity(EntityManager em) {
        MaintenanceUser maintenanceUser = new MaintenanceUser().login(DEFAULT_LOGIN).codigocelupaz(DEFAULT_CODIGOCELUPAZ);
        return maintenanceUser;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static MaintenanceUser createUpdatedEntity(EntityManager em) {
        MaintenanceUser maintenanceUser = new MaintenanceUser().login(UPDATED_LOGIN).codigocelupaz(UPDATED_CODIGOCELUPAZ);
        return maintenanceUser;
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(MaintenanceUser.class).block();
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
        maintenanceUser = createEntity(em);
    }

    @Test
    void createMaintenanceUser() throws Exception {
        int databaseSizeBeforeCreate = maintenanceUserRepository.findAll().collectList().block().size();
        // Create the MaintenanceUser
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(maintenanceUser))
            .exchange()
            .expectStatus()
            .isCreated();

        // Validate the MaintenanceUser in the database
        List<MaintenanceUser> maintenanceUserList = maintenanceUserRepository.findAll().collectList().block();
        assertThat(maintenanceUserList).hasSize(databaseSizeBeforeCreate + 1);
        MaintenanceUser testMaintenanceUser = maintenanceUserList.get(maintenanceUserList.size() - 1);
        assertThat(testMaintenanceUser.getLogin()).isEqualTo(DEFAULT_LOGIN);
        assertThat(testMaintenanceUser.getCodigocelupaz()).isEqualTo(DEFAULT_CODIGOCELUPAZ);
    }

    @Test
    void createMaintenanceUserWithExistingId() throws Exception {
        // Create the MaintenanceUser with an existing ID
        maintenanceUser.setId(1L);

        int databaseSizeBeforeCreate = maintenanceUserRepository.findAll().collectList().block().size();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(maintenanceUser))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the MaintenanceUser in the database
        List<MaintenanceUser> maintenanceUserList = maintenanceUserRepository.findAll().collectList().block();
        assertThat(maintenanceUserList).hasSize(databaseSizeBeforeCreate);
    }

    @Test
    void checkLoginIsRequired() throws Exception {
        int databaseSizeBeforeTest = maintenanceUserRepository.findAll().collectList().block().size();
        // set the field null
        maintenanceUser.setLogin(null);

        // Create the MaintenanceUser, which fails.

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(maintenanceUser))
            .exchange()
            .expectStatus()
            .isBadRequest();

        List<MaintenanceUser> maintenanceUserList = maintenanceUserRepository.findAll().collectList().block();
        assertThat(maintenanceUserList).hasSize(databaseSizeBeforeTest);
    }

    @Test
    void checkCodigocelupazIsRequired() throws Exception {
        int databaseSizeBeforeTest = maintenanceUserRepository.findAll().collectList().block().size();
        // set the field null
        maintenanceUser.setCodigocelupaz(null);

        // Create the MaintenanceUser, which fails.

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(maintenanceUser))
            .exchange()
            .expectStatus()
            .isBadRequest();

        List<MaintenanceUser> maintenanceUserList = maintenanceUserRepository.findAll().collectList().block();
        assertThat(maintenanceUserList).hasSize(databaseSizeBeforeTest);
    }

    @Test
    void getAllMaintenanceUsers() {
        // Initialize the database
        maintenanceUserRepository.save(maintenanceUser).block();

        // Get all the maintenanceUserList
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
            .value(hasItem(maintenanceUser.getId().intValue()))
            .jsonPath("$.[*].login")
            .value(hasItem(DEFAULT_LOGIN))
            .jsonPath("$.[*].codigocelupaz")
            .value(hasItem(DEFAULT_CODIGOCELUPAZ));
    }

    @Test
    void getMaintenanceUser() {
        // Initialize the database
        maintenanceUserRepository.save(maintenanceUser).block();

        // Get the maintenanceUser
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, maintenanceUser.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(maintenanceUser.getId().intValue()))
            .jsonPath("$.login")
            .value(is(DEFAULT_LOGIN))
            .jsonPath("$.codigocelupaz")
            .value(is(DEFAULT_CODIGOCELUPAZ));
    }

    @Test
    void getNonExistingMaintenanceUser() {
        // Get the maintenanceUser
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingMaintenanceUser() throws Exception {
        // Initialize the database
        maintenanceUserRepository.save(maintenanceUser).block();

        int databaseSizeBeforeUpdate = maintenanceUserRepository.findAll().collectList().block().size();

        // Update the maintenanceUser
        MaintenanceUser updatedMaintenanceUser = maintenanceUserRepository.findById(maintenanceUser.getId()).block();
        updatedMaintenanceUser.login(UPDATED_LOGIN).codigocelupaz(UPDATED_CODIGOCELUPAZ);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, updatedMaintenanceUser.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(updatedMaintenanceUser))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the MaintenanceUser in the database
        List<MaintenanceUser> maintenanceUserList = maintenanceUserRepository.findAll().collectList().block();
        assertThat(maintenanceUserList).hasSize(databaseSizeBeforeUpdate);
        MaintenanceUser testMaintenanceUser = maintenanceUserList.get(maintenanceUserList.size() - 1);
        assertThat(testMaintenanceUser.getLogin()).isEqualTo(UPDATED_LOGIN);
        assertThat(testMaintenanceUser.getCodigocelupaz()).isEqualTo(UPDATED_CODIGOCELUPAZ);
    }

    @Test
    void putNonExistingMaintenanceUser() throws Exception {
        int databaseSizeBeforeUpdate = maintenanceUserRepository.findAll().collectList().block().size();
        maintenanceUser.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, maintenanceUser.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(maintenanceUser))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the MaintenanceUser in the database
        List<MaintenanceUser> maintenanceUserList = maintenanceUserRepository.findAll().collectList().block();
        assertThat(maintenanceUserList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchMaintenanceUser() throws Exception {
        int databaseSizeBeforeUpdate = maintenanceUserRepository.findAll().collectList().block().size();
        maintenanceUser.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(maintenanceUser))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the MaintenanceUser in the database
        List<MaintenanceUser> maintenanceUserList = maintenanceUserRepository.findAll().collectList().block();
        assertThat(maintenanceUserList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamMaintenanceUser() throws Exception {
        int databaseSizeBeforeUpdate = maintenanceUserRepository.findAll().collectList().block().size();
        maintenanceUser.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(maintenanceUser))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the MaintenanceUser in the database
        List<MaintenanceUser> maintenanceUserList = maintenanceUserRepository.findAll().collectList().block();
        assertThat(maintenanceUserList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateMaintenanceUserWithPatch() throws Exception {
        // Initialize the database
        maintenanceUserRepository.save(maintenanceUser).block();

        int databaseSizeBeforeUpdate = maintenanceUserRepository.findAll().collectList().block().size();

        // Update the maintenanceUser using partial update
        MaintenanceUser partialUpdatedMaintenanceUser = new MaintenanceUser();
        partialUpdatedMaintenanceUser.setId(maintenanceUser.getId());

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedMaintenanceUser.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedMaintenanceUser))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the MaintenanceUser in the database
        List<MaintenanceUser> maintenanceUserList = maintenanceUserRepository.findAll().collectList().block();
        assertThat(maintenanceUserList).hasSize(databaseSizeBeforeUpdate);
        MaintenanceUser testMaintenanceUser = maintenanceUserList.get(maintenanceUserList.size() - 1);
        assertThat(testMaintenanceUser.getLogin()).isEqualTo(DEFAULT_LOGIN);
        assertThat(testMaintenanceUser.getCodigocelupaz()).isEqualTo(DEFAULT_CODIGOCELUPAZ);
    }

    @Test
    void fullUpdateMaintenanceUserWithPatch() throws Exception {
        // Initialize the database
        maintenanceUserRepository.save(maintenanceUser).block();

        int databaseSizeBeforeUpdate = maintenanceUserRepository.findAll().collectList().block().size();

        // Update the maintenanceUser using partial update
        MaintenanceUser partialUpdatedMaintenanceUser = new MaintenanceUser();
        partialUpdatedMaintenanceUser.setId(maintenanceUser.getId());

        partialUpdatedMaintenanceUser.login(UPDATED_LOGIN).codigocelupaz(UPDATED_CODIGOCELUPAZ);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedMaintenanceUser.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedMaintenanceUser))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the MaintenanceUser in the database
        List<MaintenanceUser> maintenanceUserList = maintenanceUserRepository.findAll().collectList().block();
        assertThat(maintenanceUserList).hasSize(databaseSizeBeforeUpdate);
        MaintenanceUser testMaintenanceUser = maintenanceUserList.get(maintenanceUserList.size() - 1);
        assertThat(testMaintenanceUser.getLogin()).isEqualTo(UPDATED_LOGIN);
        assertThat(testMaintenanceUser.getCodigocelupaz()).isEqualTo(UPDATED_CODIGOCELUPAZ);
    }

    @Test
    void patchNonExistingMaintenanceUser() throws Exception {
        int databaseSizeBeforeUpdate = maintenanceUserRepository.findAll().collectList().block().size();
        maintenanceUser.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, maintenanceUser.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(maintenanceUser))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the MaintenanceUser in the database
        List<MaintenanceUser> maintenanceUserList = maintenanceUserRepository.findAll().collectList().block();
        assertThat(maintenanceUserList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchMaintenanceUser() throws Exception {
        int databaseSizeBeforeUpdate = maintenanceUserRepository.findAll().collectList().block().size();
        maintenanceUser.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(maintenanceUser))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the MaintenanceUser in the database
        List<MaintenanceUser> maintenanceUserList = maintenanceUserRepository.findAll().collectList().block();
        assertThat(maintenanceUserList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamMaintenanceUser() throws Exception {
        int databaseSizeBeforeUpdate = maintenanceUserRepository.findAll().collectList().block().size();
        maintenanceUser.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(maintenanceUser))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the MaintenanceUser in the database
        List<MaintenanceUser> maintenanceUserList = maintenanceUserRepository.findAll().collectList().block();
        assertThat(maintenanceUserList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteMaintenanceUser() {
        // Initialize the database
        maintenanceUserRepository.save(maintenanceUser).block();

        int databaseSizeBeforeDelete = maintenanceUserRepository.findAll().collectList().block().size();

        // Delete the maintenanceUser
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, maintenanceUser.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        List<MaintenanceUser> maintenanceUserList = maintenanceUserRepository.findAll().collectList().block();
        assertThat(maintenanceUserList).hasSize(databaseSizeBeforeDelete - 1);
    }
}
