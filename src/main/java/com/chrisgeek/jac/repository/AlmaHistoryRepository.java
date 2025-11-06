package com.chrisgeek.jac.repository;

import com.chrisgeek.jac.domain.AlmaHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the AlmaHistory entity.
 */
@SuppressWarnings("unused")
@Repository
public interface AlmaHistoryRepository extends ReactiveCrudRepository<AlmaHistory, Long>, AlmaHistoryRepositoryInternal {
    Flux<AlmaHistory> findAllBy(Pageable pageable);

    @Override
    Mono<AlmaHistory> findOneWithEagerRelationships(Long id);

    @Override
    Flux<AlmaHistory> findAllWithEagerRelationships();

    @Override
    Flux<AlmaHistory> findAllWithEagerRelationships(Pageable page);

    @Query("SELECT * FROM alma_history entity WHERE entity.alma_id = :id")
    Flux<AlmaHistory> findByAlma(Long id);

    @Query("SELECT * FROM alma_history entity WHERE entity.alma_id IS NULL")
    Flux<AlmaHistory> findAllWhereAlmaIsNull();

    @Query(
        "SELECT ah.id, ah.fecha, ah.fechafin, ah.sector, ah.codigocelupaz, ah.alma_id, ah.cell_id, ah.privilege_id " +
        "FROM alma_history ah " +
        "INNER JOIN user_permission up ON ah.codigocelupaz = up.codigocelupaz " +
        "WHERE up.user_id = :userId"
    )
    Flux<AlmaHistory> findAllWhereCodigocelupazAndUser(Long userId);

    @Query("SELECT * FROM alma_history entity WHERE entity.cell_id = :id")
    Flux<AlmaHistory> findByCell(Long id);

    @Query("SELECT * FROM alma_history entity WHERE entity.cell_id IS NULL")
    Flux<AlmaHistory> findAllWhereCellIsNull();

    @Query("SELECT * FROM alma_history entity WHERE entity.privilege_id = :id")
    Flux<AlmaHistory> findByPrivilege(Long id);

    @Query("SELECT * FROM alma_history entity WHERE entity.privilege_id IS NULL")
    Flux<AlmaHistory> findAllWherePrivilegeIsNull();

    @Override
    <S extends AlmaHistory> Mono<S> save(S entity);

    @Override
    Flux<AlmaHistory> findAll();

    @Override
    Mono<AlmaHistory> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface AlmaHistoryRepositoryInternal {
    <S extends AlmaHistory> Mono<S> save(S entity);

    Flux<AlmaHistory> findAllBy(Pageable pageable);

    Flux<AlmaHistory> findAll();

    Mono<AlmaHistory> findById(Long id);
    // this is not supported at the moment because of https://github.com/jhipster/generator-jhipster/issues/18269
    // Flux<AlmaHistory> findAllBy(Pageable pageable, Criteria criteria);

    Mono<AlmaHistory> findOneWithEagerRelationships(Long id);

    Flux<AlmaHistory> findAllWithEagerRelationships();

    Flux<AlmaHistory> findAllWithEagerRelationships(Pageable page);

    Mono<Void> deleteById(Long id);
}
