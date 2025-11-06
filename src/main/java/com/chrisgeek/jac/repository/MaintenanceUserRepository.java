package com.chrisgeek.jac.repository;

import com.chrisgeek.jac.domain.MaintenanceUser;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the MaintenanceUser entity.
 */
@SuppressWarnings("unused")
@Repository
public interface MaintenanceUserRepository extends ReactiveCrudRepository<MaintenanceUser, Long>, MaintenanceUserRepositoryInternal {
    Flux<MaintenanceUser> findAllBy(Pageable pageable);

    @Override
    <S extends MaintenanceUser> Mono<S> save(S entity);

    @Override
    Flux<MaintenanceUser> findAll();

    @Override
    Mono<MaintenanceUser> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface MaintenanceUserRepositoryInternal {
    <S extends MaintenanceUser> Mono<S> save(S entity);

    Flux<MaintenanceUser> findAllBy(Pageable pageable);

    Flux<MaintenanceUser> findAll();

    Mono<MaintenanceUser> findById(Long id);
    // this is not supported at the moment because of https://github.com/jhipster/generator-jhipster/issues/18269
    // Flux<MaintenanceUser> findAllBy(Pageable pageable, Criteria criteria);
}
