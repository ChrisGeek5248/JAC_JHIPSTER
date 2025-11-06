package com.chrisgeek.jac.repository;

import com.chrisgeek.jac.domain.Privilege;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the Privilege entity.
 */
@SuppressWarnings("unused")
@Repository
public interface PrivilegeRepository extends ReactiveCrudRepository<Privilege, Long>, PrivilegeRepositoryInternal {
    Flux<Privilege> findAllBy(Pageable pageable);

    @Override
    <S extends Privilege> Mono<S> save(S entity);

    @Override
    Flux<Privilege> findAll();

    @Override
    Mono<Privilege> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface PrivilegeRepositoryInternal {
    <S extends Privilege> Mono<S> save(S entity);

    Flux<Privilege> findAllBy(Pageable pageable);

    Flux<Privilege> findAll();

    Mono<Privilege> findById(Long id);
    // this is not supported at the moment because of https://github.com/jhipster/generator-jhipster/issues/18269
    // Flux<Privilege> findAllBy(Pageable pageable, Criteria criteria);
}
