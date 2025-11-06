package com.chrisgeek.jac.repository;

import com.chrisgeek.jac.domain.CellType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the CellType entity.
 */
@SuppressWarnings("unused")
@Repository
public interface CellTypeRepository extends ReactiveCrudRepository<CellType, Long>, CellTypeRepositoryInternal {
    Flux<CellType> findAllBy(Pageable pageable);

    @Override
    <S extends CellType> Mono<S> save(S entity);

    @Override
    Flux<CellType> findAll();

    @Override
    Mono<CellType> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface CellTypeRepositoryInternal {
    <S extends CellType> Mono<S> save(S entity);

    Flux<CellType> findAllBy(Pageable pageable);

    Flux<CellType> findAll();

    Mono<CellType> findById(Long id);
    // this is not supported at the moment because of https://github.com/jhipster/generator-jhipster/issues/18269
    // Flux<CellType> findAllBy(Pageable pageable, Criteria criteria);
}
