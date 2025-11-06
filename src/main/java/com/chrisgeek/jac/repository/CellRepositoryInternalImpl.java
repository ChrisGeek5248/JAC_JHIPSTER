package com.chrisgeek.jac.repository;

import com.chrisgeek.jac.domain.Cell;
import com.chrisgeek.jac.repository.rowmapper.CellRowMapper;
import com.chrisgeek.jac.repository.rowmapper.CellTypeRowMapper;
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
 * Spring Data R2DBC custom repository implementation for the Cell entity.
 */
@SuppressWarnings("unused")
class CellRepositoryInternalImpl extends SimpleR2dbcRepository<Cell, Long> implements CellRepositoryInternal {

    private final DatabaseClient db;
    private final R2dbcEntityTemplate r2dbcEntityTemplate;
    private final EntityManager entityManager;

    private final CellTypeRowMapper celltypeMapper;
    private final CellRowMapper cellMapper;

    private static final Table entityTable = Table.aliased("cell", EntityManager.ENTITY_ALIAS);
    private static final Table cellTypeTable = Table.aliased("cell_type", "cellType");

    public CellRepositoryInternalImpl(
        R2dbcEntityTemplate template,
        EntityManager entityManager,
        CellTypeRowMapper celltypeMapper,
        CellRowMapper cellMapper,
        R2dbcEntityOperations entityOperations,
        R2dbcConverter converter
    ) {
        super(
            new MappingRelationalEntityInformation(converter.getMappingContext().getRequiredPersistentEntity(Cell.class)),
            entityOperations,
            converter
        );
        this.db = template.getDatabaseClient();
        this.r2dbcEntityTemplate = template;
        this.entityManager = entityManager;
        this.celltypeMapper = celltypeMapper;
        this.cellMapper = cellMapper;
    }

    @Override
    public Flux<Cell> findAllBy(Pageable pageable) {
        return createQuery(pageable, null).all();
    }

    RowsFetchSpec<Cell> createQuery(Pageable pageable, Condition whereClause) {
        List<Expression> columns = CellSqlHelper.getColumns(entityTable, EntityManager.ENTITY_ALIAS);
        columns.addAll(CellTypeSqlHelper.getColumns(cellTypeTable, "cellType"));
        SelectFromAndJoinCondition selectFrom = Select
            .builder()
            .select(columns)
            .from(entityTable)
            .leftOuterJoin(cellTypeTable)
            .on(Column.create("cell_type_id", entityTable))
            .equals(Column.create("id", cellTypeTable));
        // we do not support Criteria here for now as of https://github.com/jhipster/generator-jhipster/issues/18269
        String select = entityManager.createSelect(selectFrom, Cell.class, pageable, whereClause);
        return db.sql(select).map(this::process);
    }

    @Override
    public Flux<Cell> findAll() {
        return findAllBy(null);
    }

    @Override
    public Mono<Cell> findById(Long id) {
        Comparison whereClause = Conditions.isEqual(entityTable.column("id"), Conditions.just(id.toString()));
        return createQuery(null, whereClause).one();
    }

    @Override
    public Mono<Cell> findOneWithEagerRelationships(Long id) {
        return findById(id);
    }

    @Override
    public Flux<Cell> findAllWithEagerRelationships() {
        return findAll();
    }

    @Override
    public Flux<Cell> findAllWithEagerRelationships(Pageable page) {
        return findAllBy(page);
    }

    private Cell process(Row row, RowMetadata metadata) {
        Cell entity = cellMapper.apply(row, "e");
        entity.setCellType(celltypeMapper.apply(row, "cellType"));
        return entity;
    }

    @Override
    public <S extends Cell> Mono<S> save(S entity) {
        return super.save(entity);
    }
}
