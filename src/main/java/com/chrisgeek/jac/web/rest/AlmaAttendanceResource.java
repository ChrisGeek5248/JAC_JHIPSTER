package com.chrisgeek.jac.web.rest;

import com.chrisgeek.jac.domain.AlmaAttendance;
import com.chrisgeek.jac.repository.AlmaAttendanceRepository;
import com.chrisgeek.jac.web.rest.errors.BadRequestAlertException;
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
 * REST controller for managing {@link com.chrisgeek.jac.domain.AlmaAttendance}.
 */
@RestController
@RequestMapping("/api/alma-attendances")
@Transactional
public class AlmaAttendanceResource {

    private final Logger log = LoggerFactory.getLogger(AlmaAttendanceResource.class);

    private static final String ENTITY_NAME = "almaAttendance";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final AlmaAttendanceRepository almaAttendanceRepository;

    public AlmaAttendanceResource(AlmaAttendanceRepository almaAttendanceRepository) {
        this.almaAttendanceRepository = almaAttendanceRepository;
    }

    /**
     * {@code POST  /alma-attendances} : Create a new almaAttendance.
     *
     * @param almaAttendance the almaAttendance to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new almaAttendance, or with status {@code 400 (Bad Request)} if the almaAttendance has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public Mono<ResponseEntity<AlmaAttendance>> createAlmaAttendance(@RequestBody AlmaAttendance almaAttendance) throws URISyntaxException {
        log.debug("REST request to save AlmaAttendance : {}", almaAttendance);
        if (almaAttendance.getId() != null) {
            throw new BadRequestAlertException("A new almaAttendance cannot already have an ID", ENTITY_NAME, "idexists");
        }
        return almaAttendanceRepository
            .save(almaAttendance)
            .map(result -> {
                try {
                    return ResponseEntity
                        .created(new URI("/api/alma-attendances/" + result.getId()))
                        .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                        .body(result);
                } catch (URISyntaxException e) {
                    throw new RuntimeException(e);
                }
            });
    }

    /**
     * {@code PUT  /alma-attendances/:id} : Updates an existing almaAttendance.
     *
     * @param id the id of the almaAttendance to save.
     * @param almaAttendance the almaAttendance to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated almaAttendance,
     * or with status {@code 400 (Bad Request)} if the almaAttendance is not valid,
     * or with status {@code 500 (Internal Server Error)} if the almaAttendance couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public Mono<ResponseEntity<AlmaAttendance>> updateAlmaAttendance(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody AlmaAttendance almaAttendance
    ) throws URISyntaxException {
        log.debug("REST request to update AlmaAttendance : {}, {}", id, almaAttendance);
        if (almaAttendance.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, almaAttendance.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return almaAttendanceRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                return almaAttendanceRepository
                    .save(almaAttendance)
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
     * {@code PATCH  /alma-attendances/:id} : Partial updates given fields of an existing almaAttendance, field will ignore if it is null
     *
     * @param id the id of the almaAttendance to save.
     * @param almaAttendance the almaAttendance to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated almaAttendance,
     * or with status {@code 400 (Bad Request)} if the almaAttendance is not valid,
     * or with status {@code 404 (Not Found)} if the almaAttendance is not found,
     * or with status {@code 500 (Internal Server Error)} if the almaAttendance couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public Mono<ResponseEntity<AlmaAttendance>> partialUpdateAlmaAttendance(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody AlmaAttendance almaAttendance
    ) throws URISyntaxException {
        log.debug("REST request to partial update AlmaAttendance partially : {}, {}", id, almaAttendance);
        if (almaAttendance.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, almaAttendance.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return almaAttendanceRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                Mono<AlmaAttendance> result = almaAttendanceRepository
                    .findById(almaAttendance.getId())
                    .map(existingAlmaAttendance -> {
                        if (almaAttendance.getPermiso() != null) {
                            existingAlmaAttendance.setPermiso(almaAttendance.getPermiso());
                        }
                        if (almaAttendance.getAsistio() != null) {
                            existingAlmaAttendance.setAsistio(almaAttendance.getAsistio());
                        }
                        if (almaAttendance.getPrivilegio() != null) {
                            existingAlmaAttendance.setPrivilegio(almaAttendance.getPrivilegio());
                        }

                        return existingAlmaAttendance;
                    })
                    .flatMap(almaAttendanceRepository::save);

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
     * {@code GET  /alma-attendances} : get all the almaAttendances.
     *
     * @param pageable the pagination information.
     * @param request a {@link ServerHttpRequest} request.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of almaAttendances in body.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<List<AlmaAttendance>>> getAllAlmaAttendances(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        ServerHttpRequest request,
        @RequestParam(required = false, defaultValue = "true") boolean eagerload
    ) {
        log.debug("REST request to get a page of AlmaAttendances");

        return almaAttendanceRepository
            .count()
            .zipWith(almaAttendanceRepository.findAllBy(pageable).collectList())
            .map(tuple -> {
                List<AlmaAttendance> list = tuple.getT2();

                // 💡 Solo para forzar el getter y asegurar que se serialice
                list.forEach(a -> {
                    if (a.getAlmaHistory() != null && a.getAlmaHistory().getAlma() != null) {
                        // Se llama getAlma() para asegurar que Jackson lo detecte (aunque no lo uses)
                        a.getAlmaHistory().getAlma().getName();
                    }
                });

                return ResponseEntity
                    .ok()
                    .headers(
                        PaginationUtil.generatePaginationHttpHeaders(
                            UriComponentsBuilder.fromHttpRequest(request),
                            new PageImpl<>(list, pageable, tuple.getT1())
                        )
                    )
                    .body(list);
            });
    }

    /**
     * {@code GET  /alma-attendances/:id} : get the "id" almaAttendance.
     *
     * @param id the id of the almaAttendance to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the almaAttendance, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<AlmaAttendance>> getAlmaAttendance(@PathVariable Long id) {
        log.debug("REST request to get AlmaAttendance : {}", id);
        Mono<AlmaAttendance> almaAttendance = almaAttendanceRepository.findOneWithEagerRelationships(id);
        return ResponseUtil.wrapOrNotFound(almaAttendance);
    }

    /**
     * {@code DELETE  /alma-attendances/:id} : delete the "id" almaAttendance.
     *
     * @param id the id of the almaAttendance to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteAlmaAttendance(@PathVariable Long id) {
        log.debug("REST request to delete AlmaAttendance : {}", id);
        return almaAttendanceRepository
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
