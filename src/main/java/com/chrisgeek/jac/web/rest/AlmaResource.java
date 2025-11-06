package com.chrisgeek.jac.web.rest;

import com.chrisgeek.jac.domain.Alma;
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
 * REST controller for managing {@link com.chrisgeek.jac.domain.Alma}.
 */
@RestController
@RequestMapping("/api/almas")
@Transactional
public class AlmaResource {

    private final Logger log = LoggerFactory.getLogger(AlmaResource.class);

    private static final String ENTITY_NAME = "alma";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final AlmaRepository almaRepository;

    public AlmaResource(AlmaRepository almaRepository) {
        this.almaRepository = almaRepository;
    }

    /**
     * {@code POST  /almas} : Create a new alma.
     *
     * @param alma the alma to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new alma, or with status {@code 400 (Bad Request)} if the alma has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public Mono<ResponseEntity<Alma>> createAlma(@Valid @RequestBody Alma alma) throws URISyntaxException {
        log.debug("REST request to save Alma : {}", alma);
        if (alma.getId() != null) {
            throw new BadRequestAlertException("A new alma cannot already have an ID", ENTITY_NAME, "idexists");
        }
        return almaRepository
            .save(alma)
            .map(result -> {
                try {
                    return ResponseEntity
                        .created(new URI("/api/almas/" + result.getId()))
                        .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                        .body(result);
                } catch (URISyntaxException e) {
                    throw new RuntimeException(e);
                }
            });
    }

    /**
     * {@code PUT  /almas/:id} : Updates an existing alma.
     *
     * @param id the id of the alma to save.
     * @param alma the alma to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated alma,
     * or with status {@code 400 (Bad Request)} if the alma is not valid,
     * or with status {@code 500 (Internal Server Error)} if the alma couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public Mono<ResponseEntity<Alma>> updateAlma(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody Alma alma
    ) throws URISyntaxException {
        log.debug("REST request to update Alma : {}, {}", id, alma);
        if (alma.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, alma.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return almaRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                return almaRepository
                    .save(alma)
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
     * {@code PATCH  /almas/:id} : Partial updates given fields of an existing alma, field will ignore if it is null
     *
     * @param id the id of the alma to save.
     * @param alma the alma to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated alma,
     * or with status {@code 400 (Bad Request)} if the alma is not valid,
     * or with status {@code 404 (Not Found)} if the alma is not found,
     * or with status {@code 500 (Internal Server Error)} if the alma couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public Mono<ResponseEntity<Alma>> partialUpdateAlma(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody Alma alma
    ) throws URISyntaxException {
        log.debug("REST request to partial update Alma partially : {}, {}", id, alma);
        if (alma.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, alma.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return almaRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                Mono<Alma> result = almaRepository
                    .findById(alma.getId())
                    .map(existingAlma -> {
                        if (alma.getName() != null) {
                            existingAlma.setName(alma.getName());
                        }
                        if (alma.getEmail() != null) {
                            existingAlma.setEmail(alma.getEmail());
                        }
                        if (alma.getPhone() != null) {
                            existingAlma.setPhone(alma.getPhone());
                        }
                        if (alma.getDepartment() != null) {
                            existingAlma.setDepartment(alma.getDepartment());
                        }
                        if (alma.getMunicipality() != null) {
                            existingAlma.setMunicipality(alma.getMunicipality());
                        }
                        if (alma.getColony() != null) {
                            existingAlma.setColony(alma.getColony());
                        }
                        if (alma.getDescription() != null) {
                            existingAlma.setDescription(alma.getDescription());
                        }
                        if (alma.getFoto() != null) {
                            existingAlma.setFoto(alma.getFoto());
                        }
                        if (alma.getFotoContentType() != null) {
                            existingAlma.setFotoContentType(alma.getFotoContentType());
                        }
                        if (alma.getBlobformat() != null) {
                            existingAlma.setBlobformat(alma.getBlobformat());
                        }
                        if (alma.getDatebirth() != null) {
                            existingAlma.setDatebirth(alma.getDatebirth());
                        }
                        if (alma.getSocial() != null) {
                            existingAlma.setSocial(alma.getSocial());
                        }
                        if (alma.getDocument() != null) {
                            existingAlma.setDocument(alma.getDocument());
                        }
                        if (alma.getOcupation() != null) {
                            existingAlma.setOcupation(alma.getOcupation());
                        }
                        if (alma.getMemberSince() != null) {
                            existingAlma.setMemberSince(alma.getMemberSince());
                        }

                        return existingAlma;
                    })
                    .flatMap(almaRepository::save);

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
     * {@code GET  /almas} : get all the almas.
     *
     * @param pageable the pagination information.
     * @param request a {@link ServerHttpRequest} request.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of almas in body.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<List<Alma>>> getAllAlmas(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        ServerHttpRequest request
    ) {
        log.debug("REST request to get a page of Almas");
        return almaRepository
            .count()
            .zipWith(almaRepository.findAllBy(pageable).collectList())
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
     * {@code GET  /almas/:id} : get the "id" alma.
     *
     * @param id the id of the alma to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the alma, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<Alma>> getAlma(@PathVariable Long id) {
        log.debug("REST request to get Alma : {}", id);
        Mono<Alma> alma = almaRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(alma);
    }

    /**
     * {@code DELETE  /almas/:id} : delete the "id" alma.
     *
     * @param id the id of the alma to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteAlma(@PathVariable Long id) {
        log.debug("REST request to delete Alma : {}", id);
        return almaRepository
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
