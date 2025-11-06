package com.chrisgeek.jac.repository;

import com.chrisgeek.jac.domain.MeetingMaster;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the MeetingMaster entity.
 */
@SuppressWarnings("unused")
@Repository
public interface MeetingMasterRepository extends ReactiveCrudRepository<MeetingMaster, Long>, MeetingMasterRepositoryInternal {
    Flux<MeetingMaster> findAllBy(Pageable pageable);

    @Override
    <S extends MeetingMaster> Mono<S> save(S entity);

    @Override
    Flux<MeetingMaster> findAll();

    @Override
    Mono<MeetingMaster> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface MeetingMasterRepositoryInternal {
    <S extends MeetingMaster> Mono<S> save(S entity);

    Flux<MeetingMaster> findAllBy(Pageable pageable);

    Flux<MeetingMaster> findAll();

    Mono<MeetingMaster> findById(Long id);
    // this is not supported at the moment because of https://github.com/jhipster/generator-jhipster/issues/18269
    // Flux<MeetingMaster> findAllBy(Pageable pageable, Criteria criteria);
}
