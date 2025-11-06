package com.chrisgeek.jac.web.rest;

import com.chrisgeek.jac.domain.Alma;
import com.chrisgeek.jac.domain.AlmaHistory;
import com.chrisgeek.jac.repository.AlmaHistoryRepository;
import com.chrisgeek.jac.repository.AlmaRepository;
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
 * REST controller for managing {@link com.chrisgeek.jac.domain.AlmaHistory}.
 */
@RestController
@RequestMapping("/api/alma-histories")
@Transactional
public class AlmaHistoryResource {

    private final Logger log = LoggerFactory.getLogger(AlmaHistoryResource.class);

    private static final String ENTITY_NAME = "almaHistory";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final AlmaHistoryRepository almaHistoryRepository;
    private final AlmaRepository almaRepository;

    public AlmaHistoryResource(AlmaHistoryRepository almaHistoryRepository, AlmaRepository almaRepository) {
        this.almaHistoryRepository = almaHistoryRepository;
        this.almaRepository = almaRepository;
    }

    /**
     * {@code POST  /alma-histories} : Create a new almaHistory.
     *
     * @param almaHistory the almaHistory to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new almaHistory, or with status {@code 400 (Bad Request)} if the almaHistory has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public Mono<ResponseEntity<AlmaHistory>> createAlmaHistory(@Valid @RequestBody AlmaHistory almaHistory) throws URISyntaxException {
        log.debug("REST request to save AlmaHistory : {}", almaHistory);
        if (almaHistory.getId() != null) {
            throw new BadRequestAlertException("A new almaHistory cannot already have an ID", ENTITY_NAME, "idexists");
        }
        return almaHistoryRepository
            .save(almaHistory)
            .map(result -> {
                try {
                    return ResponseEntity
                        .created(new URI("/api/alma-histories/" + result.getId()))
                        .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                        .body(result);
                } catch (URISyntaxException e) {
                    throw new RuntimeException(e);
                }
            });
    }

    /**
     * {@code PUT  /alma-histories/:id} : Updates an existing almaHistory.
     *
     * @param id the id of the almaHistory to save.
     * @param almaHistory the almaHistory to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated almaHistory,
     * or with status {@code 400 (Bad Request)} if the almaHistory is not valid,
     * or with status {@code 500 (Internal Server Error)} if the almaHistory couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public Mono<ResponseEntity<AlmaHistory>> updateAlmaHistory(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody AlmaHistory almaHistory
    ) throws URISyntaxException {
        log.debug("REST request to update AlmaHistory : {}, {}", id, almaHistory);
        if (almaHistory.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, almaHistory.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return almaHistoryRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                return almaHistoryRepository
                    .save(almaHistory)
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
     * {@code PATCH  /alma-histories/:id} : Partial updates given fields of an existing almaHistory, field will ignore if it is null
     *
     * @param id the id of the almaHistory to save.
     * @param almaHistory the almaHistory to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated almaHistory,
     * or with status {@code 400 (Bad Request)} if the almaHistory is not valid,
     * or with status {@code 404 (Not Found)} if the almaHistory is not found,
     * or with status {@code 500 (Internal Server Error)} if the almaHistory couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public Mono<ResponseEntity<AlmaHistory>> partialUpdateAlmaHistory(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody AlmaHistory almaHistory
    ) throws URISyntaxException {
        log.debug("REST request to partial update AlmaHistory partially : {}, {}", id, almaHistory);
        if (almaHistory.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, almaHistory.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return almaHistoryRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                Mono<AlmaHistory> result = almaHistoryRepository
                    .findById(almaHistory.getId())
                    .map(existingAlmaHistory -> {
                        if (almaHistory.getFecha() != null) {
                            existingAlmaHistory.setFecha(almaHistory.getFecha());
                        }
                        if (almaHistory.getFechafin() != null) {
                            existingAlmaHistory.setFechafin(almaHistory.getFechafin());
                        }
                        if (almaHistory.getSector() != null) {
                            existingAlmaHistory.setSector(almaHistory.getSector());
                        }
                        if (almaHistory.getCodigocelupaz() != null) {
                            existingAlmaHistory.setCodigocelupaz(almaHistory.getCodigocelupaz());
                        }

                        return existingAlmaHistory;
                    })
                    .flatMap(almaHistoryRepository::save);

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
     * {@code GET  /alma-histories} : get all the almaHistories.
     *
     * @param pageable the pagination information.
     * @param request a {@link ServerHttpRequest} request.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of almaHistories in body.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<List<AlmaHistory>>> getAllAlmaHistories(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        ServerHttpRequest request,
        @RequestParam(required = false, defaultValue = "true") boolean eagerload
    ) {
        log.debug("REST request to get a page of AlmaHistories");
        return almaHistoryRepository
            .count()
            .zipWith(almaHistoryRepository.findAllBy(pageable).collectList())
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

    @GetMapping(value = "/byuser/{user}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<List<AlmaHistory>>> getAllAlmaHistoriesByUser(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @PathVariable("user") Long id,
        ServerHttpRequest request
    ) {
        log.debug("REST request to get AlmaHistories by user {}", id);

        return almaHistoryRepository
            .findAllWhereCodigocelupazAndUser(id)
            .flatMap(history -> {
                Long almaId = history.getAlmaId();
                if (almaId == null) {
                    log.warn("No almaId for AlmaHistory ID: {}", history.getId());
                    return Mono.just(history);
                }
                return almaRepository
                    .findById(almaId)
                    .map(alma -> {
                        history.setAlma(alma);
                        return history;
                    })
                    .switchIfEmpty(
                        Mono.fromCallable(() -> {
                            log.warn("Alma not found for almaId={}", almaId);
                            return history;
                        })
                    )
                    .onErrorResume(ex -> {
                        log.error("Error fetching Alma for almaId=" + almaId, ex);
                        return Mono.just(history);
                    });
            })
            .collectList()
            .map(list -> {
                int start = (int) pageable.getOffset();
                int end = Math.min((start + pageable.getPageSize()), list.size());
                List<AlmaHistory> pageContent = list.subList(start, end);

                return ResponseEntity
                    .ok()
                    .headers(
                        PaginationUtil.generatePaginationHttpHeaders(
                            UriComponentsBuilder.fromHttpRequest(request),
                            new PageImpl<>(pageContent, pageable, list.size())
                        )
                    )
                    .body(pageContent);
            });
    }

    /**
     * {@code GET  /alma-histories/:id} : get the "id" almaHistory.
     *
     * @param id the id of the almaHistory to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the almaHistory, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<AlmaHistory>> getAlmaHistory(@PathVariable Long id) {
        log.debug("REST request to get AlmaHistory : {}", id);
        Mono<AlmaHistory> almaHistory = almaHistoryRepository.findOneWithEagerRelationships(id);
        return ResponseUtil.wrapOrNotFound(almaHistory);
    }

    /**
     * {@code DELETE  /alma-histories/:id} : delete the "id" almaHistory.
     *
     * @param id the id of the almaHistory to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteAlmaHistory(@PathVariable Long id) {
        log.debug("REST request to delete AlmaHistory : {}", id);
        return almaHistoryRepository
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
