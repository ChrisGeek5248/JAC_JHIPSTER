package com.chrisgeek.jac.web.rest;

import com.chrisgeek.jac.domain.Cell;
import com.chrisgeek.jac.repository.CellRepository;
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
 * REST controller for managing {@link com.chrisgeek.jac.domain.Cell}.
 */
@RestController
@RequestMapping("/api/cells")
@Transactional
public class CellResource {

    private final Logger log = LoggerFactory.getLogger(CellResource.class);

    private static final String ENTITY_NAME = "cell";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final CellRepository cellRepository;

    public CellResource(CellRepository cellRepository) {
        this.cellRepository = cellRepository;
    }

    /**
     * {@code POST  /cells} : Create a new cell.
     *
     * @param cell the cell to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new cell, or with status {@code 400 (Bad Request)} if the cell has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public Mono<ResponseEntity<Cell>> createCell(@RequestBody Cell cell) throws URISyntaxException {
        log.debug("REST request to save Cell : {}", cell);
        if (cell.getId() != null) {
            throw new BadRequestAlertException("A new cell cannot already have an ID", ENTITY_NAME, "idexists");
        }
        return cellRepository
            .save(cell)
            .map(result -> {
                try {
                    return ResponseEntity
                        .created(new URI("/api/cells/" + result.getId()))
                        .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                        .body(result);
                } catch (URISyntaxException e) {
                    throw new RuntimeException(e);
                }
            });
    }

    /**
     * {@code PUT  /cells/:id} : Updates an existing cell.
     *
     * @param id the id of the cell to save.
     * @param cell the cell to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated cell,
     * or with status {@code 400 (Bad Request)} if the cell is not valid,
     * or with status {@code 500 (Internal Server Error)} if the cell couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public Mono<ResponseEntity<Cell>> updateCell(@PathVariable(value = "id", required = false) final Long id, @RequestBody Cell cell)
        throws URISyntaxException {
        log.debug("REST request to update Cell : {}, {}", id, cell);
        if (cell.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, cell.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return cellRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                return cellRepository
                    .save(cell)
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
     * {@code PATCH  /cells/:id} : Partial updates given fields of an existing cell, field will ignore if it is null
     *
     * @param id the id of the cell to save.
     * @param cell the cell to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated cell,
     * or with status {@code 400 (Bad Request)} if the cell is not valid,
     * or with status {@code 404 (Not Found)} if the cell is not found,
     * or with status {@code 500 (Internal Server Error)} if the cell couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public Mono<ResponseEntity<Cell>> partialUpdateCell(
        @PathVariable(value = "id", required = false) final Long id,
        @RequestBody Cell cell
    ) throws URISyntaxException {
        log.debug("REST request to partial update Cell partially : {}, {}", id, cell);
        if (cell.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, cell.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return cellRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                Mono<Cell> result = cellRepository
                    .findById(cell.getId())
                    .map(existingCell -> {
                        if (cell.getStartDate() != null) {
                            existingCell.setStartDate(cell.getStartDate());
                        }
                        if (cell.getDescription() != null) {
                            existingCell.setDescription(cell.getDescription());
                        }

                        return existingCell;
                    })
                    .flatMap(cellRepository::save);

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
     * {@code GET  /cells} : get all the cells.
     *
     * @param pageable the pagination information.
     * @param request a {@link ServerHttpRequest} request.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of cells in body.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<List<Cell>>> getAllCells(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        ServerHttpRequest request,
        @RequestParam(required = false, defaultValue = "true") boolean eagerload
    ) {
        log.debug("REST request to get a page of Cells");
        return cellRepository
            .count()
            .zipWith(cellRepository.findAllBy(pageable).collectList())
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
     * {@code GET  /cells/:id} : get the "id" cell.
     *
     * @param id the id of the cell to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the cell, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<Cell>> getCell(@PathVariable Long id) {
        log.debug("REST request to get Cell : {}", id);
        Mono<Cell> cell = cellRepository.findOneWithEagerRelationships(id);
        return ResponseUtil.wrapOrNotFound(cell);
    }

    /**
     * {@code DELETE  /cells/:id} : delete the "id" cell.
     *
     * @param id the id of the cell to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteCell(@PathVariable Long id) {
        log.debug("REST request to delete Cell : {}", id);
        return cellRepository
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
