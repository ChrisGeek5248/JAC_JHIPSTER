package com.chrisgeek.jac.repository;

import com.chrisgeek.jac.domain.Alma;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the Alma entity.
 */
@SuppressWarnings("unused")
@Repository
public interface AlmaRepository extends ReactiveCrudRepository<Alma, Long>, AlmaRepositoryInternal {
    Flux<Alma> findAllBy(Pageable pageable);

    @Override
    <S extends Alma> Mono<S> save(S entity);

    @Override
    Flux<Alma> findAll();

    @Override
    Mono<Alma> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface AlmaRepositoryInternal {
    <S extends Alma> Mono<S> save(S entity);

    Flux<Alma> findAllBy(Pageable pageable);

    Flux<Alma> findAll();

    Mono<Alma> findById(Long id);
    // this is not supported at the moment because of https://github.com/jhipster/generator-jhipster/issues/18269
    // Flux<Alma> findAllBy(Pageable pageable, Criteria criteria);
}
