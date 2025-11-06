package com.chrisgeek.jac.web.rest;

import com.chrisgeek.jac.domain.MaintenanceUser;
import com.chrisgeek.jac.repository.MaintenanceUserRepository;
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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.reactive.ResponseUtil;

/**
 * REST controller for managing {@link com.chrisgeek.jac.domain.MaintenanceUser}.
 */
@RestController
@RequestMapping("/api/maintenance-users")
@Transactional
public class MaintenanceUserResource {

    private final Logger log = LoggerFactory.getLogger(MaintenanceUserResource.class);

    private static final String ENTITY_NAME = "maintenanceUser";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final MaintenanceUserRepository maintenanceUserRepository;

    public MaintenanceUserResource(MaintenanceUserRepository maintenanceUserRepository) {
        this.maintenanceUserRepository = maintenanceUserRepository;
    }

    /**
     * {@code POST  /maintenance-users} : Create a new maintenanceUser.
     *
     * @param maintenanceUser the maintenanceUser to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new maintenanceUser, or with status {@code 400 (Bad Request)} if the maintenanceUser has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public Mono<ResponseEntity<MaintenanceUser>> createMaintenanceUser(@Valid @RequestBody MaintenanceUser maintenanceUser)
        throws URISyntaxException {
        log.debug("REST request to save MaintenanceUser : {}", maintenanceUser);
        if (maintenanceUser.getId() != null) {
            throw new BadRequestAlertException("A new maintenanceUser cannot already have an ID", ENTITY_NAME, "idexists");
        }
        return maintenanceUserRepository
            .save(maintenanceUser)
            .map(result -> {
                try {
                    return ResponseEntity
                        .created(new URI("/api/maintenance-users/" + result.getId()))
                        .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                        .body(result);
                } catch (URISyntaxException e) {
                    throw new RuntimeException(e);
                }
            });
    }

    /**
     * {@code PUT  /maintenance-users/:id} : Updates an existing maintenanceUser.
     *
     * @param id the id of the maintenanceUser to save.
     * @param maintenanceUser the maintenanceUser to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated maintenanceUser,
     * or with status {@code 400 (Bad Request)} if the maintenanceUser is not valid,
     * or with status {@code 500 (Internal Server Error)} if the maintenanceUser couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public Mono<ResponseEntity<MaintenanceUser>> updateMaintenanceUser(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody MaintenanceUser maintenanceUser
    ) throws URISyntaxException {
        log.debug("REST request to update MaintenanceUser : {}, {}", id, maintenanceUser);
        if (maintenanceUser.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, maintenanceUser.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return maintenanceUserRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                return maintenanceUserRepository
                    .save(maintenanceUser)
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
     * {@code PATCH  /maintenance-users/:id} : Partial updates given fields of an existing maintenanceUser, field will ignore if it is null
     *
     * @param id the id of the maintenanceUser to save.
     * @param maintenanceUser the maintenanceUser to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated maintenanceUser,
     * or with status {@code 400 (Bad Request)} if the maintenanceUser is not valid,
     * or with status {@code 404 (Not Found)} if the maintenanceUser is not found,
     * or with status {@code 500 (Internal Server Error)} if the maintenanceUser couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public Mono<ResponseEntity<MaintenanceUser>> partialUpdateMaintenanceUser(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody MaintenanceUser maintenanceUser
    ) throws URISyntaxException {
        log.debug("REST request to partial update MaintenanceUser partially : {}, {}", id, maintenanceUser);
        if (maintenanceUser.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, maintenanceUser.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return maintenanceUserRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                Mono<MaintenanceUser> result = maintenanceUserRepository
                    .findById(maintenanceUser.getId())
                    .map(existingMaintenanceUser -> {
                        if (maintenanceUser.getLogin() != null) {
                            existingMaintenanceUser.setLogin(maintenanceUser.getLogin());
                        }
                        if (maintenanceUser.getCodigocelupaz() != null) {
                            existingMaintenanceUser.setCodigocelupaz(maintenanceUser.getCodigocelupaz());
                        }

                        return existingMaintenanceUser;
                    })
                    .flatMap(maintenanceUserRepository::save);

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
     * {@code GET  /maintenance-users} : get all the maintenanceUsers.
     *
     * @param pageable the pagination information.
     * @param request a {@link ServerHttpRequest} request.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of maintenanceUsers in body.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<List<MaintenanceUser>>> getAllMaintenanceUsers(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        ServerHttpRequest request
    ) {
        log.debug("REST request to get a page of MaintenanceUsers");
        return maintenanceUserRepository
            .count()
            .zipWith(maintenanceUserRepository.findAllBy(pageable).collectList())
            .map(countWithEntities ->
                ResponseEntity
                    .ok()
                    .headers(
                        PaginationUtil.generatePaginationHttpHeaders(
                            UriComponentsBuilder.fromHttpRequest(request),
                            new PageImpl<>(countWithEntities.getT2(), pageable, countWithEntities.getT1())
                        )
                    )
                    .body(countWithEntities.getT2())
            );
    }

    /**
     * {@code GET  /maintenance-users/:id} : get the "id" maintenanceUser.
     *
     * @param id the id of the maintenanceUser to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the maintenanceUser, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<MaintenanceUser>> getMaintenanceUser(@PathVariable Long id) {
        log.debug("REST request to get MaintenanceUser : {}", id);
        Mono<MaintenanceUser> maintenanceUser = maintenanceUserRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(maintenanceUser);
    }

    /**
     * {@code DELETE  /maintenance-users/:id} : delete the "id" maintenanceUser.
     *
     * @param id the id of the maintenanceUser to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteMaintenanceUser(@PathVariable Long id) {
        log.debug("REST request to delete MaintenanceUser : {}", id);
        return maintenanceUserRepository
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
