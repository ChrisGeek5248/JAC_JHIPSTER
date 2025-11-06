package com.chrisgeek.jac.web.rest;

import com.chrisgeek.jac.domain.UserPermission;
import com.chrisgeek.jac.repository.UserPermissionRepository;
import com.chrisgeek.jac.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.reactive.ResponseUtil;

/**
 * REST controller for managing {@link com.chrisgeek.jac.domain.UserPermission}.
 */
@RestController
@RequestMapping("/api/user-permissions")
@Transactional
public class UserPermissionResource {

    private final Logger log = LoggerFactory.getLogger(UserPermissionResource.class);

    private static final String ENTITY_NAME = "userPermission";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final UserPermissionRepository userPermissionRepository;

    public UserPermissionResource(UserPermissionRepository userPermissionRepository) {
        this.userPermissionRepository = userPermissionRepository;
    }

    /**
     * {@code POST  /user-permissions} : Create a new userPermission.
     *
     * @param userPermission the userPermission to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new userPermission, or with status {@code 400 (Bad Request)} if the userPermission has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public Mono<ResponseEntity<UserPermission>> createUserPermission(@Valid @RequestBody UserPermission userPermission)
        throws URISyntaxException {
        log.debug("REST request to save UserPermission : {}", userPermission);
        if (userPermission.getId() != null) {
            throw new BadRequestAlertException("A new userPermission cannot already have an ID", ENTITY_NAME, "idexists");
        }
        return userPermissionRepository
            .save(userPermission)
            .map(result -> {
                try {
                    return ResponseEntity
                        .created(new URI("/api/user-permissions/" + result.getId()))
                        .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                        .body(result);
                } catch (URISyntaxException e) {
                    throw new RuntimeException(e);
                }
            });
    }

    /**
     * {@code PUT  /user-permissions/:id} : Updates an existing userPermission.
     *
     * @param id the id of the userPermission to save.
     * @param userPermission the userPermission to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated userPermission,
     * or with status {@code 400 (Bad Request)} if the userPermission is not valid,
     * or with status {@code 500 (Internal Server Error)} if the userPermission couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public Mono<ResponseEntity<UserPermission>> updateUserPermission(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody UserPermission userPermission
    ) throws URISyntaxException {
        log.debug("REST request to update UserPermission : {}, {}", id, userPermission);
        if (userPermission.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, userPermission.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return userPermissionRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                return userPermissionRepository
                    .save(userPermission)
                    .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
                    .map(result ->
                        ResponseEntity
                            .ok()
                            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                            .body(result)
                    );
            });
    }

    /**
     * {@code PATCH  /user-permissions/:id} : Partial updates given fields of an existing userPermission, field will ignore if it is null
     *
     * @param id the id of the userPermission to save.
     * @param userPermission the userPermission to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated userPermission,
     * or with status {@code 400 (Bad Request)} if the userPermission is not valid,
     * or with status {@code 404 (Not Found)} if the userPermission is not found,
     * or with status {@code 500 (Internal Server Error)} if the userPermission couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public Mono<ResponseEntity<UserPermission>> partialUpdateUserPermission(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody UserPermission userPermission
    ) throws URISyntaxException {
        log.debug("REST request to partial update UserPermission partially : {}, {}", id, userPermission);
        if (userPermission.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, userPermission.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return userPermissionRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                Mono<UserPermission> result = userPermissionRepository
                    .findById(userPermission.getId())
                    .map(existingUserPermission -> {
                        if (userPermission.getCodigocelupaz() != null) {
                            existingUserPermission.setCodigocelupaz(userPermission.getCodigocelupaz());
                        }

                        return existingUserPermission;
                    })
                    .flatMap(userPermissionRepository::save);

                return result
                    .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
                    .map(res ->
                        ResponseEntity
                            .ok()
                            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, res.getId().toString()))
                            .body(res)
                    );
            });
    }

    /**
     * {@code GET  /user-permissions} : get all the userPermissions.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of userPermissions in body.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<List<UserPermission>> getAllUserPermissions(@RequestParam(required = false, defaultValue = "true") boolean eagerload) {
        log.debug("REST request to get all UserPermissions");
        if (eagerload) {
            return userPermissionRepository.findAllWithEagerRelationships().collectList();
        } else {
            return userPermissionRepository.findAll().collectList();
        }
    }

    /**
     * {@code GET  /user-permissions} : get all the userPermissions as a stream.
     * @return the {@link Flux} of userPermissions.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_NDJSON_VALUE)
    public Flux<UserPermission> getAllUserPermissionsAsStream() {
        log.debug("REST request to get all UserPermissions as a stream");
        return userPermissionRepository.findAll();
    }

    /**
     * {@code GET  /user-permissions/:id} : get the "id" userPermission.
     *
     * @param id the id of the userPermission to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the userPermission, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<UserPermission>> getUserPermission(@PathVariable Long id) {
        log.debug("REST request to get UserPermission : {}", id);
        Mono<UserPermission> userPermission = userPermissionRepository.findOneWithEagerRelationships(id);
        return ResponseUtil.wrapOrNotFound(userPermission);
    }

    /**
     * {@code DELETE  /user-permissions/:id} : delete the "id" userPermission.
     *
     * @param id the id of the userPermission to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteUserPermission(@PathVariable Long id) {
        log.debug("REST request to delete UserPermission : {}", id);
        return userPermissionRepository
            .deleteById(id)
            .then(
                Mono.just(
                    ResponseEntity
                        .noContent()
                        .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
                        .build()
                )
            );
    }
}
