package com.chrisgeek.jac.web.rest;

import com.chrisgeek.jac.domain.MeetingMaster;
import com.chrisgeek.jac.repository.MeetingMasterRepository;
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
 * REST controller for managing {@link com.chrisgeek.jac.domain.MeetingMaster}.
 */
@RestController
@RequestMapping("/api/meeting-masters")
@Transactional
public class MeetingMasterResource {

    private final Logger log = LoggerFactory.getLogger(MeetingMasterResource.class);

    private static final String ENTITY_NAME = "meetingMaster";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final MeetingMasterRepository meetingMasterRepository;

    public MeetingMasterResource(MeetingMasterRepository meetingMasterRepository) {
        this.meetingMasterRepository = meetingMasterRepository;
    }

    /**
     * {@code POST  /meeting-masters} : Create a new meetingMaster.
     *
     * @param meetingMaster the meetingMaster to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new meetingMaster, or with status {@code 400 (Bad Request)} if the meetingMaster has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public Mono<ResponseEntity<MeetingMaster>> createMeetingMaster(@Valid @RequestBody MeetingMaster meetingMaster)
        throws URISyntaxException {
        log.debug("REST request to save MeetingMaster : {}", meetingMaster);
        if (meetingMaster.getId() != null) {
            throw new BadRequestAlertException("A new meetingMaster cannot already have an ID", ENTITY_NAME, "idexists");
        }
        return meetingMasterRepository
            .save(meetingMaster)
            .map(result -> {
                try {
                    return ResponseEntity
                        .created(new URI("/api/meeting-masters/" + result.getId()))
                        .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
                        .body(result);
                } catch (URISyntaxException e) {
                    throw new RuntimeException(e);
                }
            });
    }

    /**
     * {@code PUT  /meeting-masters/:id} : Updates an existing meetingMaster.
     *
     * @param id the id of the meetingMaster to save.
     * @param meetingMaster the meetingMaster to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated meetingMaster,
     * or with status {@code 400 (Bad Request)} if the meetingMaster is not valid,
     * or with status {@code 500 (Internal Server Error)} if the meetingMaster couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public Mono<ResponseEntity<MeetingMaster>> updateMeetingMaster(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody MeetingMaster meetingMaster
    ) throws URISyntaxException {
        log.debug("REST request to update MeetingMaster : {}, {}", id, meetingMaster);
        if (meetingMaster.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, meetingMaster.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return meetingMasterRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                return meetingMasterRepository
                    .save(meetingMaster)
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
     * {@code PATCH  /meeting-masters/:id} : Partial updates given fields of an existing meetingMaster, field will ignore if it is null
     *
     * @param id the id of the meetingMaster to save.
     * @param meetingMaster the meetingMaster to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated meetingMaster,
     * or with status {@code 400 (Bad Request)} if the meetingMaster is not valid,
     * or with status {@code 404 (Not Found)} if the meetingMaster is not found,
     * or with status {@code 500 (Internal Server Error)} if the meetingMaster couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public Mono<ResponseEntity<MeetingMaster>> partialUpdateMeetingMaster(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody MeetingMaster meetingMaster
    ) throws URISyntaxException {
        log.debug("REST request to partial update MeetingMaster partially : {}, {}", id, meetingMaster);
        if (meetingMaster.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, meetingMaster.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return meetingMasterRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                Mono<MeetingMaster> result = meetingMasterRepository
                    .findById(meetingMaster.getId())
                    .map(existingMeetingMaster -> {
                        if (meetingMaster.getDatemeeting() != null) {
                            existingMeetingMaster.setDatemeeting(meetingMaster.getDatemeeting());
                        }
                        if (meetingMaster.getOfrenda() != null) {
                            existingMeetingMaster.setOfrenda(meetingMaster.getOfrenda());
                        }
                        if (meetingMaster.getVisitacor() != null) {
                            existingMeetingMaster.setVisitacor(meetingMaster.getVisitacor());
                        }
                        if (meetingMaster.getVisitatu() != null) {
                            existingMeetingMaster.setVisitatu(meetingMaster.getVisitatu());
                        }
                        if (meetingMaster.getRealizada() != null) {
                            existingMeetingMaster.setRealizada(meetingMaster.getRealizada());
                        }
                        if (meetingMaster.getNote() != null) {
                            existingMeetingMaster.setNote(meetingMaster.getNote());
                        }
                        if (meetingMaster.getDoneby() != null) {
                            existingMeetingMaster.setDoneby(meetingMaster.getDoneby());
                        }
                        if (meetingMaster.getFoto() != null) {
                            existingMeetingMaster.setFoto(meetingMaster.getFoto());
                        }
                        if (meetingMaster.getFotoContentType() != null) {
                            existingMeetingMaster.setFotoContentType(meetingMaster.getFotoContentType());
                        }
                        if (meetingMaster.getEvento() != null) {
                            existingMeetingMaster.setEvento(meetingMaster.getEvento());
                        }
                        if (meetingMaster.getTema() != null) {
                            existingMeetingMaster.setTema(meetingMaster.getTema());
                        }

                        return existingMeetingMaster;
                    })
                    .flatMap(meetingMasterRepository::save);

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
     * {@code GET  /meeting-masters} : get all the meetingMasters.
     *
     * @param pageable the pagination information.
     * @param request a {@link ServerHttpRequest} request.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of meetingMasters in body.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<List<MeetingMaster>>> getAllMeetingMasters(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        ServerHttpRequest request
    ) {
        log.debug("REST request to get a page of MeetingMasters");
        return meetingMasterRepository
            .count()
            .zipWith(meetingMasterRepository.findAllBy(pageable).collectList())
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
     * {@code GET  /meeting-masters/:id} : get the "id" meetingMaster.
     *
     * @param id the id of the meetingMaster to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the meetingMaster, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<MeetingMaster>> getMeetingMaster(@PathVariable Long id) {
        log.debug("REST request to get MeetingMaster : {}", id);
        Mono<MeetingMaster> meetingMaster = meetingMasterRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(meetingMaster);
    }

    /**
     * {@code DELETE  /meeting-masters/:id} : delete the "id" meetingMaster.
     *
     * @param id the id of the meetingMaster to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteMeetingMaster(@PathVariable Long id) {
        log.debug("REST request to delete MeetingMaster : {}", id);
        return meetingMasterRepository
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
