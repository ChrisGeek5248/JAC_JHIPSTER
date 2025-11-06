package com.chrisgeek.jac.repository;

import com.chrisgeek.jac.domain.Attendance;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the Attendance entity.
 */
@SuppressWarnings("unused")
@Repository
public interface AttendanceRepository extends ReactiveCrudRepository<Attendance, Long>, AttendanceRepositoryInternal {
    Flux<Attendance> findAllBy(Pageable pageable);

    @Override
    Mono<Attendance> findOneWithEagerRelationships(Long id);

    @Override
    Flux<Attendance> findAllWithEagerRelationships();

    @Override
    Flux<Attendance> findAllWithEagerRelationships(Pageable page);

    @Query("SELECT * FROM attendance entity WHERE entity.member_id = :id")
    Flux<Attendance> findByMember(Long id);

    @Query("SELECT * FROM attendance entity WHERE entity.member_id IS NULL")
    Flux<Attendance> findAllWhereMemberIsNull();

    @Query("SELECT * FROM attendance entity WHERE entity.meeting_master_id = :id")
    Flux<Attendance> findByMeetingMaster(Long id);

    @Query("SELECT * FROM attendance entity WHERE entity.meeting_master_id IS NULL")
    Flux<Attendance> findAllWhereMeetingMasterIsNull();

    @Override
    <S extends Attendance> Mono<S> save(S entity);

    @Override
    Flux<Attendance> findAll();

    @Override
    Mono<Attendance> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface AttendanceRepositoryInternal {
    <S extends Attendance> Mono<S> save(S entity);

    Flux<Attendance> findAllBy(Pageable pageable);

    Flux<Attendance> findAll();

    Mono<Attendance> findById(Long id);
    // this is not supported at the moment because of https://github.com/jhipster/generator-jhipster/issues/18269
    // Flux<Attendance> findAllBy(Pageable pageable, Criteria criteria);

    Mono<Attendance> findOneWithEagerRelationships(Long id);

    Flux<Attendance> findAllWithEagerRelationships();

    Flux<Attendance> findAllWithEagerRelationships(Pageable page);

    Mono<Void> deleteById(Long id);
}
