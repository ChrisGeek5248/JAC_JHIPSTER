package com.chrisgeek.jac.web.rest;

import com.chrisgeek.jac.domain.CellType;
import com.chrisgeek.jac.repository.CellTypeRepository;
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
 * REST controller for managing {@link com.chrisgeek.jac.domain.CellType}.
 */
@RestController
@RequestMapping("/api/cell-types")
@Transactional
public class CellTypeResource {

    private final Logger log = LoggerFactory.getLogger(CellTypeResource.class);

    private static final String ENTITY_NAME = "cellType";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final CellTypeRepository cellTypeRepository;

    public CellTypeResource(CellTypeRepository cellTypeRepository) {
        this.cellTypeRepository = cellTypeRepository;
    }

    /**
     * {@code POST  /cell-types} : Create a new cellType.
     *
     * @param cellType the cellType to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new cellType, or with status {@code 400 (Bad Request)} if the cellType has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public Mono<ResponseEntity<CellType>> createCellType(@Valid @RequestBody CellType cellType) throws URISyntaxException {
        log.debug("REST request to save CellType : {}", cellType);
        if (cellType.getId() != null) {
            throw new BadRequestAlertException("A new cellType cannot already have an ID", ENTITY_NAME, "idexists");
        }
        return cellTypeRepository
            .save(cellType)
            .map(result -> {
                try {
                    return ResponseEntity
                        .created(new URI("/api/cell-types/" + result.getId()))
                        .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                        .body(result);
                } catch (URISyntaxException e) {
                    throw new RuntimeException(e);
                }
            });
    }

    /**
     * {@code PUT  /cell-types/:id} : Updates an existing cellType.
     *
     * @param id the id of the cellType to save.
     * @param cellType the cellType to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated cellType,
     * or with status {@code 400 (Bad Request)} if the cellType is not valid,
     * or with status {@code 500 (Internal Server Error)} if the cellType couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public Mono<ResponseEntity<CellType>> updateCellType(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody CellType cellType
    ) throws URISyntaxException {
        log.debug("REST request to update CellType : {}, {}", id, cellType);
        if (cellType.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, cellType.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return cellTypeRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                return cellTypeRepository
                    .save(cellType)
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
     * {@code PATCH  /cell-types/:id} : Partial updates given fields of an existing cellType, field will ignore if it is null
     *
     * @param id the id of the cellType to save.
     * @param cellType the cellType to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated cellType,
     * or with status {@code 400 (Bad Request)} if the cellType is not valid,
     * or with status {@code 404 (Not Found)} if the cellType is not found,
     * or with status {@code 500 (Internal Server Error)} if the cellType couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public Mono<ResponseEntity<CellType>> partialUpdateCellType(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody CellType cellType
    ) throws URISyntaxException {
        log.debug("REST request to partial update CellType partially : {}, {}", id, cellType);
        if (cellType.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, cellType.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return cellTypeRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                Mono<CellType> result = cellTypeRepository
                    .findById(cellType.getId())
                    .map(existingCellType -> {
                        if (cellType.getName() != null) {
                            existingCellType.setName(cellType.getName());
                        }

                        return existingCellType;
                    })
                    .flatMap(cellTypeRepository::save);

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
     * {@code GET  /cell-types} : get all the cellTypes.
     *
     * @param pageable the pagination information.
     * @param request a {@link ServerHttpRequest} request.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of cellTypes in body.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<List<CellType>>> getAllCellTypes(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        ServerHttpRequest request
    ) {
        log.debug("REST request to get a page of CellTypes");
        return cellTypeRepository
            .count()
            .zipWith(cellTypeRepository.findAllBy(pageable).collectList())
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
     * {@code GET  /cell-types/:id} : get the "id" cellType.
     *
     * @param id the id of the cellType to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the cellType, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<CellType>> getCellType(@PathVariable Long id) {
        log.debug("REST request to get CellType : {}", id);
        Mono<CellType> cellType = cellTypeRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(cellType);
    }

    /**
     * {@code DELETE  /cell-types/:id} : delete the "id" cellType.
     *
     * @param id the id of the cellType to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteCellType(@PathVariable Long id) {
        log.debug("REST request to delete CellType : {}", id);
        return cellTypeRepository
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
