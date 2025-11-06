package com.chrisgeek.jac.repository;

import com.chrisgeek.jac.domain.UserPermission;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the UserPermission entity.
 */
@SuppressWarnings("unused")
@Repository
public interface UserPermissionRepository extends ReactiveCrudRepository<UserPermission, Long>, UserPermissionRepositoryInternal {
    @Override
    Mono<UserPermission> findOneWithEagerRelationships(Long id);

    @Override
    Flux<UserPermission> findAllWithEagerRelationships();

    @Override
    Flux<UserPermission> findAllWithEagerRelationships(Pageable page);

    @Query("SELECT * FROM user_permission entity WHERE entity.user_id = :id")
    Flux<UserPermission> findByUser(Long id);

    @Query("SELECT * FROM user_permission entity WHERE entity.user_id IS NULL")
    Flux<UserPermission> findAllWhereUserIsNull();

    @Override
    <S extends UserPermission> Mono<S> save(S entity);

    @Override
    Flux<UserPermission> findAll();

    @Override
    Mono<UserPermission> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface UserPermissionRepositoryInternal {
    <S extends UserPermission> Mono<S> save(S entity);

    Flux<UserPermission> findAllBy(Pageable pageable);

    Flux<UserPermission> findAll();

    Mono<UserPermission> findById(Long id);
    // this is not supported at the moment because of https://github.com/jhipster/generator-jhipster/issues/18269
    // Flux<UserPermission> findAllBy(Pageable pageable, Criteria criteria);

    Mono<UserPermission> findOneWithEagerRelationships(Long id);

    Flux<UserPermission> findAllWithEagerRelationships();

    Flux<UserPermission> findAllWithEagerRelationships(Pageable page);

    Mono<Void> deleteById(Long id);
}
