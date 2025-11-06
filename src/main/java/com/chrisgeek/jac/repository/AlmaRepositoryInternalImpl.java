package com.chrisgeek.jac.repository;

import com.chrisgeek.jac.domain.Alma;
import com.chrisgeek.jac.repository.rowmapper.AlmaRowMapper;
import io.r2dbc.spi.Row;
import io.r2dbc.spi.RowMetadata;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.convert.R2dbcConverter;
import org.springframework.data.r2dbc.core.R2dbcEntityOperations;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.r2dbc.repository.support.SimpleR2dbcRepository;
import org.springframework.data.relational.core.sql.Comparison;
import org.springframework.data.relational.core.sql.Condition;
import org.springframework.data.relational.core.sql.Conditions;
import org.springframework.data.relational.core.sql.Expression;
import org.springframework.data.relational.core.sql.Select;
import org.springframework.data.relational.core.sql.SelectBuilder.SelectFromAndJoin;
import org.springframework.data.relational.core.sql.Table;
import org.springframework.data.relational.repository.support.MappingRelationalEntityInformation;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.r2dbc.core.RowsFetchSpec;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC custom repository implementation for the Alma entity.
 */
@SuppressWarnings("unused")
class AlmaRepositoryInternalImpl extends SimpleR2dbcRepository<Alma, Long> implements AlmaRepositoryInternal {

    private final DatabaseClient db;
    private final R2dbcEntityTemplate r2dbcEntityTemplate;
    private final EntityManager entityManager;

    private final AlmaRowMapper almaMapper;

    private static final Table entityTable = Table.aliased("alma", EntityManager.ENTITY_ALIAS);

    public AlmaRepositoryInternalImpl(
        R2dbcEntityTemplate template,
        EntityManager entityManager,
        AlmaRowMapper almaMapper,
        R2dbcEntityOperations entityOperations,
        R2dbcConverter converter
    ) {
        super(
            new MappingRelationalEntityInformation(converter.getMappingContext().getRequiredPersistentEntity(Alma.class)),
            entityOperations,
            converter
        );
        this.db = template.getDatabaseClient();
        this.r2dbcEntityTemplate = template;
        this.entityManager = entityManager;
        this.almaMapper = almaMapper;
    }

    @Override
    public Flux<Alma> findAllBy(Pageable pageable) {
        return createQuery(pageable, null).all();
    }

    RowsFetchSpec<Alma> createQuery(Pageable pageable, Condition whereClause) {
        List<Expression> columns = AlmaSqlHelper.getColumns(entityTable, EntityManager.ENTITY_ALIAS);
        SelectFromAndJoin selectFrom = Select.builder().select(columns).from(entityTable);
        // we do not support Criteria here for now as of https://github.com/jhipster/generator-jhipster/issues/18269
        String select = entityManager.createSelect(selectFrom, Alma.class, pageable, whereClause);
        return db.sql(select).map(this::process);
    }

    @Override
    public Flux<Alma> findAll() {
        return findAllBy(null);
    }

    @Override
    public Mono<Alma> findById(Long id) {
        Comparison whereClause = Conditions.isEqual(entityTable.column("id"), Conditions.just(id.toString()));
        return createQuery(null, whereClause).one();
    }

    private Alma process(Row row, RowMetadata metadata) {
        Alma entity = almaMapper.apply(row, "e");
        return entity;
    }

    @Override
    public <S extends Alma> Mono<S> save(S entity) {
        return super.save(entity);
    }
}
