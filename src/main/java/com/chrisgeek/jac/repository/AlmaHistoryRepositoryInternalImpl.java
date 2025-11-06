package com.chrisgeek.jac.repository;

import com.chrisgeek.jac.domain.AlmaHistory;
import com.chrisgeek.jac.repository.rowmapper.AlmaHistoryRowMapper;
import com.chrisgeek.jac.repository.rowmapper.AlmaRowMapper;
import com.chrisgeek.jac.repository.rowmapper.CellRowMapper;
import com.chrisgeek.jac.repository.rowmapper.PrivilegeRowMapper;
import io.r2dbc.spi.Row;
import io.r2dbc.spi.RowMetadata;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.convert.R2dbcConverter;
import org.springframework.data.r2dbc.core.R2dbcEntityOperations;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.r2dbc.repository.support.SimpleR2dbcRepository;
import org.springframework.data.relational.core.sql.Column;
import org.springframework.data.relational.core.sql.Comparison;
import org.springframework.data.relational.core.sql.Condition;
import org.springframework.data.relational.core.sql.Conditions;
import org.springframework.data.relational.core.sql.Expression;
import org.springframework.data.relational.core.sql.Select;
import org.springframework.data.relational.core.sql.SelectBuilder.SelectFromAndJoinCondition;
import org.springframework.data.relational.core.sql.Table;
import org.springframework.data.relational.repository.support.MappingRelationalEntityInformation;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.r2dbc.core.RowsFetchSpec;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC custom repository implementation for the AlmaHistory entity.
 */
@SuppressWarnings("unused")
class AlmaHistoryRepositoryInternalImpl extends SimpleR2dbcRepository<AlmaHistory, Long> implements AlmaHistoryRepositoryInternal {

    private final DatabaseClient db;
    private final R2dbcEntityTemplate r2dbcEntityTemplate;
    private final EntityManager entityManager;

    private final AlmaRowMapper almaMapper;
    private final CellRowMapper cellMapper;
    private final PrivilegeRowMapper privilegeMapper;
    private final AlmaHistoryRowMapper almahistoryMapper;

    private static final Table entityTable = Table.aliased("alma_history", EntityManager.ENTITY_ALIAS);
    private static final Table almaTable = Table.aliased("alma", "alma");
    private static final Table cellTable = Table.aliased("cell", "cell");
    private static final Table privilegeTable = Table.aliased("privilege", "e_privilege");

    public AlmaHistoryRepositoryInternalImpl(
        R2dbcEntityTemplate template,
        EntityManager entityManager,
        AlmaRowMapper almaMapper,
        CellRowMapper cellMapper,
        PrivilegeRowMapper privilegeMapper,
        AlmaHistoryRowMapper almahistoryMapper,
        R2dbcEntityOperations entityOperations,
        R2dbcConverter converter
    ) {
        super(
            new MappingRelationalEntityInformation(converter.getMappingContext().getRequiredPersistentEntity(AlmaHistory.class)),
            entityOperations,
            converter
        );
        this.db = template.getDatabaseClient();
        this.r2dbcEntityTemplate = template;
        this.entityManager = entityManager;
        this.almaMapper = almaMapper;
        this.cellMapper = cellMapper;
        this.privilegeMapper = privilegeMapper;
        this.almahistoryMapper = almahistoryMapper;
    }

    @Override
    public Flux<AlmaHistory> findAllBy(Pageable pageable) {
        return createQuery(pageable, null).all();
    }

    RowsFetchSpec<AlmaHistory> createQuery(Pageable pageable, Condition whereClause) {
        List<Expression> columns = AlmaHistorySqlHelper.getColumns(entityTable, EntityManager.ENTITY_ALIAS);
        columns.addAll(AlmaSqlHelper.getColumns(almaTable, "alma"));
        columns.addAll(CellSqlHelper.getColumns(cellTable, "cell"));
        columns.addAll(PrivilegeSqlHelper.getColumns(privilegeTable, "privilege"));
        SelectFromAndJoinCondition selectFrom = Select
            .builder()
            .select(columns)
            .from(entityTable)
            .leftOuterJoin(almaTable)
            .on(Column.create("alma_id", entityTable))
            .equals(Column.create("id", almaTable))
            .leftOuterJoin(cellTable)
            .on(Column.create("cell_id", entityTable))
            .equals(Column.create("id", cellTable))
            .leftOuterJoin(privilegeTable)
            .on(Column.create("privilege_id", entityTable))
            .equals(Column.create("id", privilegeTable));
        // we do not support Criteria here for now as of https://github.com/jhipster/generator-jhipster/issues/18269
        String select = entityManager.createSelect(selectFrom, AlmaHistory.class, pageable, whereClause);
        return db.sql(select).map(this::process);
    }

    @Override
    public Flux<AlmaHistory> findAll() {
        return findAllBy(null);
    }

    @Override
    public Mono<AlmaHistory> findById(Long id) {
        Comparison whereClause = Conditions.isEqual(entityTable.column("id"), Conditions.just(id.toString()));
        return createQuery(null, whereClause).one();
    }

    @Override
    public Mono<AlmaHistory> findOneWithEagerRelationships(Long id) {
        return findById(id);
    }

    @Override
    public Flux<AlmaHistory> findAllWithEagerRelationships() {
        return findAll();
    }

    @Override
    public Flux<AlmaHistory> findAllWithEagerRelationships(Pageable page) {
        return findAllBy(page);
    }

    private AlmaHistory process(Row row, RowMetadata metadata) {
        AlmaHistory entity = almahistoryMapper.apply(row, "e");
        entity.setAlma(almaMapper.apply(row, "alma"));
        entity.setCell(cellMapper.apply(row, "cell"));
        entity.setPrivilege(privilegeMapper.apply(row, "privilege"));
        return entity;
    }

    @Override
    public <S extends AlmaHistory> Mono<S> save(S entity) {
        return super.save(entity);
    }
}
