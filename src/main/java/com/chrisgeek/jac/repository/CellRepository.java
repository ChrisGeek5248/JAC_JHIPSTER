package com.chrisgeek.jac.repository;

import com.chrisgeek.jac.domain.Cell;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the Cell entity.
 */
@SuppressWarnings("unused")
@Repository
public interface CellRepository extends ReactiveCrudRepository<Cell, Long>, CellRepositoryInternal {
    Flux<Cell> findAllBy(Pageable pageable);

    @Override
    Mono<Cell> findOneWithEagerRelationships(Long id);

    @Override
    Flux<Cell> findAllWithEagerRelationships();

    @Override
    Flux<Cell> findAllWithEagerRelationships(Pageable page);

    @Query("SELECT * FROM cell entity WHERE entity.cell_type_id = :id")
    Flux<Cell> findByCellType(Long id);

    @Query("SELECT * FROM cell entity WHERE entity.cell_type_id IS NULL")
    Flux<Cell> findAllWhereCellTypeIsNull();

    @Override
    <S extends Cell> Mono<S> save(S entity);

    @Override
    Flux<Cell> findAll();

    @Override
    Mono<Cell> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface CellRepositoryInternal {
    <S extends Cell> Mono<S> save(S entity);

    Flux<Cell> findAllBy(Pageable pageable);

    Flux<Cell> findAll();

    Mono<Cell> findById(Long id);
    // this is not supported at the moment because of https://github.com/jhipster/generator-jhipster/issues/18269
    // Flux<Cell> findAllBy(Pageable pageable, Criteria criteria);

    Mono<Cell> findOneWithEagerRelationships(Long id);

    Flux<Cell> findAllWithEagerRelationships();

    Flux<Cell> findAllWithEagerRelationships(Pageable page);

    Mono<Void> deleteById(Long id);
}
