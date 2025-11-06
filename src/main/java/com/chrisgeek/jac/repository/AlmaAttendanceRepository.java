package com.chrisgeek.jac.repository;

import com.chrisgeek.jac.domain.AlmaAttendance;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the AlmaAttendance entity.
 */
@SuppressWarnings("unused")
@Repository
public interface AlmaAttendanceRepository extends ReactiveCrudRepository<AlmaAttendance, Long>, AlmaAttendanceRepositoryInternal {
    Flux<AlmaAttendance> findAllBy(Pageable pageable);

    @Override
    Mono<AlmaAttendance> findOneWithEagerRelationships(Long id);

    @Override
    Flux<AlmaAttendance> findAllWithEagerRelationships();

    @Override
    Flux<AlmaAttendance> findAllWithEagerRelationships(Pageable page);

    @Query("SELECT * FROM alma_attendance entity WHERE entity.alma_history_id = :id")
    Flux<AlmaAttendance> findByAlmaHistory(Long id);

    @Query("SELECT * FROM alma_attendance entity WHERE entity.alma_history_id IS NULL")
    Flux<AlmaAttendance> findAllWhereAlmaHistoryIsNull();

    @Query("SELECT * FROM alma_attendance entity WHERE entity.meeting_master_id = :id")
    Flux<AlmaAttendance> findByMeetingMaster(Long id);

    @Query("SELECT * FROM alma_attendance entity WHERE entity.meeting_master_id IS NULL")
    Flux<AlmaAttendance> findAllWhereMeetingMasterIsNull();

    @Override
    <S extends AlmaAttendance> Mono<S> save(S entity);

    @Override
    Flux<AlmaAttendance> findAll();

    @Override
    Mono<AlmaAttendance> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface AlmaAttendanceRepositoryInternal {
    <S extends AlmaAttendance> Mono<S> save(S entity);

    Flux<AlmaAttendance> findAllBy(Pageable pageable);

    Flux<AlmaAttendance> findAll();

    Mono<AlmaAttendance> findById(Long id);
    // this is not supported at the moment because of https://github.com/jhipster/generator-jhipster/issues/18269
    // Flux<AlmaAttendance> findAllBy(Pageable pageable, Criteria criteria);

    Mono<AlmaAttendance> findOneWithEagerRelationships(Long id);

    Flux<AlmaAttendance> findAllWithEagerRelationships();

    Flux<AlmaAttendance> findAllWithEagerRelationships(Pageable page);

    Mono<Void> deleteById(Long id);
}
