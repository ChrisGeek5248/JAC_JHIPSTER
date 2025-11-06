package com.chrisgeek.jac.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;

import com.chrisgeek.jac.IntegrationTest;
import com.chrisgeek.jac.domain.Privilege;
import com.chrisgeek.jac.repository.EntityManager;
import com.chrisgeek.jac.repository.PrivilegeRepository;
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
 * Integration tests for the {@link PrivilegeResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class PrivilegeResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/privileges";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private PrivilegeRepository privilegeRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private Privilege privilege;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Privilege createEntity(EntityManager em) {
        Privilege privilege = new Privilege().name(DEFAULT_NAME);
        return privilege;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Privilege createUpdatedEntity(EntityManager em) {
        Privilege privilege = new Privilege().name(UPDATED_NAME);
        return privilege;
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(Privilege.class).block();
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
        privilege = createEntity(em);
    }

    @Test
    void createPrivilege() throws Exception {
        int databaseSizeBeforeCreate = privilegeRepository.findAll().collectList().block().size();
        // Create the Privilege
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(privilege))
            .exchange()
            .expectStatus()
            .isCreated();

        // Validate the Privilege in the database
        List<Privilege> privilegeList = privilegeRepository.findAll().collectList().block();
        assertThat(privilegeList).hasSize(databaseSizeBeforeCreate + 1);
        Privilege testPrivilege = privilegeList.get(privilegeList.size() - 1);
        assertThat(testPrivilege.getName()).isEqualTo(DEFAULT_NAME);
    }

    @Test
    void createPrivilegeWithExistingId() throws Exception {
        // Create the Privilege with an existing ID
        privilege.setId(1L);

        int databaseSizeBeforeCreate = privilegeRepository.findAll().collectList().block().size();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(privilege))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Privilege in the database
        List<Privilege> privilegeList = privilegeRepository.findAll().collectList().block();
        assertThat(privilegeList).hasSize(databaseSizeBeforeCreate);
    }

    @Test
    void checkNameIsRequired() throws Exception {
        int databaseSizeBeforeTest = privilegeRepository.findAll().collectList().block().size();
        // set the field null
        privilege.setName(null);

        // Create the Privilege, which fails.

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(privilege))
            .exchange()
            .expectStatus()
            .isBadRequest();

        List<Privilege> privilegeList = privilegeRepository.findAll().collectList().block();
        assertThat(privilegeList).hasSize(databaseSizeBeforeTest);
    }

    @Test
    void getAllPrivileges() {
        // Initialize the database
        privilegeRepository.save(privilege).block();

        // Get all the privilegeList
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
            .value(hasItem(privilege.getId().intValue()))
            .jsonPath("$.[*].name")
            .value(hasItem(DEFAULT_NAME));
    }

    @Test
    void getPrivilege() {
        // Initialize the database
        privilegeRepository.save(privilege).block();

        // Get the privilege
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, privilege.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(privilege.getId().intValue()))
            .jsonPath("$.name")
            .value(is(DEFAULT_NAME));
    }

    @Test
    void getNonExistingPrivilege() {
        // Get the privilege
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingPrivilege() throws Exception {
        // Initialize the database
        privilegeRepository.save(privilege).block();

        int databaseSizeBeforeUpdate = privilegeRepository.findAll().collectList().block().size();

        // Update the privilege
        Privilege updatedPrivilege = privilegeRepository.findById(privilege.getId()).block();
        updatedPrivilege.name(UPDATED_NAME);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, updatedPrivilege.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(updatedPrivilege))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Privilege in the database
        List<Privilege> privilegeList = privilegeRepository.findAll().collectList().block();
        assertThat(privilegeList).hasSize(databaseSizeBeforeUpdate);
        Privilege testPrivilege = privilegeList.get(privilegeList.size() - 1);
        assertThat(testPrivilege.getName()).isEqualTo(UPDATED_NAME);
    }

    @Test
    void putNonExistingPrivilege() throws Exception {
        int databaseSizeBeforeUpdate = privilegeRepository.findAll().collectList().block().size();
        privilege.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, privilege.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(privilege))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Privilege in the database
        List<Privilege> privilegeList = privilegeRepository.findAll().collectList().block();
        assertThat(privilegeList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchPrivilege() throws Exception {
        int databaseSizeBeforeUpdate = privilegeRepository.findAll().collectList().block().size();
        privilege.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(privilege))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Privilege in the database
        List<Privilege> privilegeList = privilegeRepository.findAll().collectList().block();
        assertThat(privilegeList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamPrivilege() throws Exception {
        int databaseSizeBeforeUpdate = privilegeRepository.findAll().collectList().block().size();
        privilege.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(TestUtil.convertObjectToJsonBytes(privilege))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Privilege in the database
        List<Privilege> privilegeList = privilegeRepository.findAll().collectList().block();
        assertThat(privilegeList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdatePrivilegeWithPatch() throws Exception {
        // Initialize the database
        privilegeRepository.save(privilege).block();

        int databaseSizeBeforeUpdate = privilegeRepository.findAll().collectList().block().size();

        // Update the privilege using partial update
        Privilege partialUpdatedPrivilege = new Privilege();
        partialUpdatedPrivilege.setId(privilege.getId());

        partialUpdatedPrivilege.name(UPDATED_NAME);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedPrivilege.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedPrivilege))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Privilege in the database
        List<Privilege> privilegeList = privilegeRepository.findAll().collectList().block();
        assertThat(privilegeList).hasSize(databaseSizeBeforeUpdate);
        Privilege testPrivilege = privilegeList.get(privilegeList.size() - 1);
        assertThat(testPrivilege.getName()).isEqualTo(UPDATED_NAME);
    }

    @Test
    void fullUpdatePrivilegeWithPatch() throws Exception {
        // Initialize the database
        privilegeRepository.save(privilege).block();

        int databaseSizeBeforeUpdate = privilegeRepository.findAll().collectList().block().size();

        // Update the privilege using partial update
        Privilege partialUpdatedPrivilege = new Privilege();
        partialUpdatedPrivilege.setId(privilege.getId());

        partialUpdatedPrivilege.name(UPDATED_NAME);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedPrivilege.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(partialUpdatedPrivilege))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Privilege in the database
        List<Privilege> privilegeList = privilegeRepository.findAll().collectList().block();
        assertThat(privilegeList).hasSize(databaseSizeBeforeUpdate);
        Privilege testPrivilege = privilegeList.get(privilegeList.size() - 1);
        assertThat(testPrivilege.getName()).isEqualTo(UPDATED_NAME);
    }

    @Test
    void patchNonExistingPrivilege() throws Exception {
        int databaseSizeBeforeUpdate = privilegeRepository.findAll().collectList().block().size();
        privilege.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, privilege.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(privilege))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Privilege in the database
        List<Privilege> privilegeList = privilegeRepository.findAll().collectList().block();
        assertThat(privilegeList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchPrivilege() throws Exception {
        int databaseSizeBeforeUpdate = privilegeRepository.findAll().collectList().block().size();
        privilege.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(privilege))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Privilege in the database
        List<Privilege> privilegeList = privilegeRepository.findAll().collectList().block();
        assertThat(privilegeList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamPrivilege() throws Exception {
        int databaseSizeBeforeUpdate = privilegeRepository.findAll().collectList().block().size();
        privilege.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(TestUtil.convertObjectToJsonBytes(privilege))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Privilege in the database
        List<Privilege> privilegeList = privilegeRepository.findAll().collectList().block();
        assertThat(privilegeList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    void deletePrivilege() {
        // Initialize the database
        privilegeRepository.save(privilege).block();

        int databaseSizeBeforeDelete = privilegeRepository.findAll().collectList().block().size();

        // Delete the privilege
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, privilege.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        List<Privilege> privilegeList = privilegeRepository.findAll().collectList().block();
        assertThat(privilegeList).hasSize(databaseSizeBeforeDelete - 1);
    }
}
