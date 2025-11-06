package com.chrisgeek.jac.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

import com.chrisgeek.jac.IntegrationTest;
import com.chrisgeek.jac.domain.UserPermission;
import com.chrisgeek.jac.repository.EntityManager;
import com.chrisgeek.jac.repository.UserPermissionRepository;
import java.time.Duration;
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
 * Integration tests for the {@link UserPermissionResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class UserPermissionResourceIT {

    private static final String DEFAULT_CODIGOCELUPAZ = "AAAAAAAAAA";
    private static final String UPDATED_CODIGOCELUPAZ = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/user-permissions";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private UserPermissionRepository userPermissionRepository;

    @Mock
    private UserPermissionRepository userPermissionRepositoryMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private UserPermission userPermission;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static UserPermission createEntity(EntityManager em) {
        UserPermission userPermission = new UserPermission().codigocelupaz(DEFAULT_CODIGOCELUPAZ);
        return userPermission;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static UserPermission createUpdatedEntity(EntityManager em) {
        UserPermission userPermission = new UserPermission().codigocelupaz(UPDATED_CODIGOCELUPAZ);
        return userPermission;
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(UserPermission.class).block();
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
        userPermission = createEntity(em);
    }

    @Test
    void createUserPermission() throws Exception {
        int databaseSizeBeforeCreate = userPermissionRepository.findAll().collectList().block().size();
        // Create the UserPermission
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(userPermission))
            .exchange()
            .expectStatus()
            .isCreated();

        // Validate the UserPermission in the database
        List<UserPermission> userPermissionList = userPermissionRepository.findAll().collectList().block();
        assertThat(userPermissionList).hasSize(databaseSizeBeforeCreate + 1);
        UserPermission testUserPermission = userPermissionList.get(userPermissionList.size() - 1);
        assertThat(testUserPermission.getCodigocelupaz()).isEqualTo(DEFAULT_CODIGOCELUPAZ);
    }

    @Test
    void createUserPermissionWithExistingId() throws Exception {
        // Create the UserPermission with an existing ID
        userPermission.setId(1L);

        int databaseSizeBeforeCreate = userPermissionRepository.findAll().collectList().block().size();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(userPermission))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the UserPermission in the database
        List<UserPermission> userPermissionList = userPermissionRepository.findAll().collectList().block();
        assertThat(userPermissionList).hasSize(databaseSizeBeforeCreate);
    }

    @Test
    void checkCodigocelupazIsRequired() throws Exception {
        int databaseSizeBeforeTest = userPermissionRepository.findAll().collectList().block().size();
        // set the field null
        userPermission.setCodigocelupaz(null);

        // Create the UserPermission, which fails.

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(userPermission))
            .exchange()
            .expectStatus()
            .isBadRequest();

        List<UserPermission> userPermissionList = userPermissionRepository.findAll().collectList().block();
        assertThat(userPermissionList).hasSize(databaseSizeBeforeTest);
    }

    @Test
    void getAllUserPermissionsAsStream() {
        // Initialize the database
        userPermissionRepository.save(userPermission).block();

        List<UserPermission> userPermissionList = webTestClient
            .get()
            .uri(ENTITY_API_URL)
            .accept(MediaType.APPLICATION_NDJSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentTypeCompatibleWith(MediaType.APPLICATION_NDJSON)
            .returnResult(UserPermission.class)
            .getResponseBody()
            .filter(userPermission::equals)
            .collectList()
            .block(Duration.ofSeconds(5));

        assertThat(userPermissionList).isNotNull();
        assertThat(userPermissionList).hasSize(1);
        UserPermission testUserPermission = userPermissionList.get(0);
        assertThat(testUserPermission.getCodigocelupaz()).isEqualTo(DEFAULT_CODIGOCELUPAZ);
    }

    @Test
    void getAllUserPermissions() {
        // Initialize the database
        userPermissionRepository.save(userPermission).block();

        // Get all the userPermissionList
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
            .value(hasItem(userPermission.getId().intValue()))
            .jsonPath("$.[*].codigocelupaz")
            .value(hasItem(DEFAULT_CODIGOCELUPAZ));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllUserPermissionsWithEagerRelationshipsIsEnabled() {
        when(userPermissionRepositoryMock.findAllWithEagerRelationships(any())).thenReturn(Flux.empty());

        webTestClient.get().uri(ENTITY_API_URL + "?eagerload=true").exchange().expectStatus().isOk();

        verify(userPermissionRepositoryMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllUserPermissionsWithEagerRelationshipsIsNotEnabled() {
        when(userPermissionRepositoryMock.findAllWithEagerRelationships(any())).thenReturn(Flux.empty());

        webTestClient.get().uri(ENTITY_API_URL + "?eagerload=false").exchange().expectStatus().isOk();
        verify(userPermissionRepositoryMock, times(1)).findAllWithEagerRelationships(any());
    }

    @Test
    void getUserPermission() {
        // Initialize the database
        userPermissionRepository.save(userPermission).block();

        // Get the userPermission
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, userPermission.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(userPermission.getId().intValue()))
            .jsonPath("$.codigocelupaz")
            .value(is(DEFAULT_CODIGOCELUPAZ));
    }

    @Test
    void getNonExistingUserPermission() {
        // Get the userPermission
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingUserPermission() throws Exception {
        // Initialize the database
        userPermissionRepository.save(userPermission).block();

        int databaseSizeBeforeUpdate = userPermissionRepository.findAll().collectList().block().size();

        // Update the userPermission
        UserPermission updatedUserPermission = userPermissionRepository.findById(userPermission.getId()).block();
        updatedUserPermission.codigocelupaz(UPDATED_CODIGOCELUPAZ);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, updatedUserPermission.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(updatedUserPermission))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the UserPermission in the database
        List<UserPermission> userPermissionList = userPermissionRepository.findAll().collectList().block();
        assertThat(userPermissionList).hasSize(databaseSizeBeforeUpdate);
        UserPermission testUserPermission = userPermissionList.get(userPermissionList.size() - 1);
        assertThat(testUserPermission.getCodigocelupaz()).isEqualTo(UPDATED_CODIGOCELUPAZ);
    }

    @Test
    void putNonExistingUserPermission() throws Exception {
        int databaseSizeBeforeUpdate = userPermissionRepository.findAll().collectList().block().size();
        userPermission.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, userPermission.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(userPermission))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the UserPermission in the database
        List<UserPermission> userPermissionList = userPermissionRepository.findAll().collectList().block();
        assertThat(userPermissionList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchUserPermission() throws Exception {
        int databaseSizeBeforeUpdate = userPermissionRepository.findAll().collectList().block().size();
        userPermission.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(userPermission))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the UserPermission in the database
        List<UserPermission> userPermissionList = userPermissionRepository.findAll().collectList().block();
        assertThat(userPermissionList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamUserPermission() throws Exception {
        int databaseSizeBeforeUpdate = userPermissionRepository.findAll().collectList().block().size();
        userPermission.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(userPermission))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the UserPermission in the database
        List<UserPermission> userPermissionList = userPermissionRepository.findAll().collectList().block();
        assertThat(userPermissionList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateUserPermissionWithPatch() throws Exception {
        // Initialize the database
        userPermissionRepository.save(userPermission).block();

        int databaseSizeBeforeUpdate = userPermissionRepository.findAll().collectList().block().size();

        // Update the userPermission using partial update
        UserPermission partialUpdatedUserPermission = new UserPermission();
        partialUpdatedUserPermission.setId(userPermission.getId());

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedUserPermission.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedUserPermission))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the UserPermission in the database
        List<UserPermission> userPermissionList = userPermissionRepository.findAll().collectList().block();
        assertThat(userPermissionList).hasSize(databaseSizeBeforeUpdate);
        UserPermission testUserPermission = userPermissionList.get(userPermissionList.size() - 1);
        assertThat(testUserPermission.getCodigocelupaz()).isEqualTo(DEFAULT_CODIGOCELUPAZ);
    }

    @Test
    void fullUpdateUserPermissionWithPatch() throws Exception {
        // Initialize the database
        userPermissionRepository.save(userPermission).block();

        int databaseSizeBeforeUpdate = userPermissionRepository.findAll().collectList().block().size();

        // Update the userPermission using partial update
        UserPermission partialUpdatedUserPermission = new UserPermission();
        partialUpdatedUserPermission.setId(userPermission.getId());

        partialUpdatedUserPermission.codigocelupaz(UPDATED_CODIGOCELUPAZ);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedUserPermission.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedUserPermission))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the UserPermission in the database
        List<UserPermission> userPermissionList = userPermissionRepository.findAll().collectList().block();
        assertThat(userPermissionList).hasSize(databaseSizeBeforeUpdate);
        UserPermission testUserPermission = userPermissionList.get(userPermissionList.size() - 1);
        assertThat(testUserPermission.getCodigocelupaz()).isEqualTo(UPDATED_CODIGOCELUPAZ);
    }

    @Test
    void patchNonExistingUserPermission() throws Exception {
        int databaseSizeBeforeUpdate = userPermissionRepository.findAll().collectList().block().size();
        userPermission.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, userPermission.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(userPermission))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the UserPermission in the database
        List<UserPermission> userPermissionList = userPermissionRepository.findAll().collectList().block();
        assertThat(userPermissionList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchUserPermission() throws Exception {
        int databaseSizeBeforeUpdate = userPermissionRepository.findAll().collectList().block().size();
        userPermission.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(userPermission))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the UserPermission in the database
        List<UserPermission> userPermissionList = userPermissionRepository.findAll().collectList().block();
        assertThat(userPermissionList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamUserPermission() throws Exception {
        int databaseSizeBeforeUpdate = userPermissionRepository.findAll().collectList().block().size();
        userPermission.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(userPermission))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the UserPermission in the database
        List<UserPermission> userPermissionList = userPermissionRepository.findAll().collectList().block();
        assertThat(userPermissionList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteUserPermission() {
        // Initialize the database
        userPermissionRepository.save(userPermission).block();

        int databaseSizeBeforeDelete = userPermissionRepository.findAll().collectList().block().size();

        // Delete the userPermission
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, userPermission.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        List<UserPermission> userPermissionList = userPermissionRepository.findAll().collectList().block();
        assertThat(userPermissionList).hasSize(databaseSizeBeforeDelete - 1);
    }
}
