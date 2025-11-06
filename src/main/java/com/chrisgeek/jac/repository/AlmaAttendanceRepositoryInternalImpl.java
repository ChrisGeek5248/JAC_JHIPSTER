package com.chrisgeek.jac.repository;

import com.chrisgeek.jac.domain.Alma;
import com.chrisgeek.jac.domain.AlmaAttendance;
import com.chrisgeek.jac.domain.AlmaHistory;
import com.chrisgeek.jac.repository.rowmapper.AlmaAttendanceRowMapper;
import com.chrisgeek.jac.repository.rowmapper.AlmaHistoryRowMapper;
import com.chrisgeek.jac.repository.rowmapper.MeetingMasterRowMapper;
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
 * Spring Data R2DBC custom repository implementation for the AlmaAttendance
 * entity.
 */
@SuppressWarnings("unused")
class AlmaAttendanceRepositoryInternalImpl extends SimpleR2dbcRepository<AlmaAttendance, Long> implements AlmaAttendanceRepositoryInternal {

    private final DatabaseClient db;
    private final R2dbcEntityTemplate r2dbcEntityTemplate;
    private final EntityManager entityManager;

    private final AlmaHistoryRowMapper almahistoryMapper;
    private final MeetingMasterRowMapper meetingmasterMapper;
    private final AlmaAttendanceRowMapper almaattendanceMapper;
    private final AlmaRepository almaRepository;

    private static final Table entityTable = Table.aliased("alma_attendance", EntityManager.ENTITY_ALIAS);
    private static final Table almaHistoryTable = Table.aliased("alma_history", "almaHistory");
    private static final Table meetingMasterTable = Table.aliased("meeting_master", "meetingMaster");

    public AlmaAttendanceRepositoryInternalImpl(
        R2dbcEntityTemplate template,
        EntityManager entityManager,
        AlmaHistoryRowMapper almahistoryMapper,
        MeetingMasterRowMapper meetingmasterMapper,
        AlmaAttendanceRowMapper almaattendanceMapper,
        R2dbcEntityOperations entityOperations,
        R2dbcConverter converter,
        AlmaRepository almaRepository
    ) {
        super(
            new MappingRelationalEntityInformation(converter.getMappingContext().getRequiredPersistentEntity(AlmaAttendance.class)),
            entityOperations,
            converter
        );
        this.db = template.getDatabaseClient();
        this.r2dbcEntityTemplate = template;
        this.entityManager = entityManager;
        this.almahistoryMapper = almahistoryMapper;
        this.meetingmasterMapper = meetingmasterMapper;
        this.almaattendanceMapper = almaattendanceMapper;
        this.almaRepository = almaRepository;
    }

    @Override
    public Flux<AlmaAttendance> findAllBy(Pageable pageable) {
        return createQuery(pageable, null)
            .all()
            .flatMap(attendance -> {
                AlmaHistory almaHistory = attendance.getAlmaHistory();
                if (almaHistory != null && almaHistory.getAlmaId() != null) {
                    // Verificamos si el almaId está presente y buscamos el objeto completo
                    return almaRepository
                        .findById(almaHistory.getAlmaId())
                        .map(alma -> {
                            almaHistory.setAlma(alma); // ← AQUÍ va la línea que mencionabas
                            return attendance;
                        });
                } else {
                    return Mono.just(attendance);
                }
            });
    }

    RowsFetchSpec<AlmaAttendance> createQuery(Pageable pageable, Condition whereClause) {
        List<Expression> columns = AlmaAttendanceSqlHelper.getColumns(entityTable, EntityManager.ENTITY_ALIAS);
        columns.addAll(AlmaHistorySqlHelper.getColumns(almaHistoryTable, "almaHistory"));
        columns.addAll(MeetingMasterSqlHelper.getColumns(meetingMasterTable, "meetingMaster"));
        SelectFromAndJoinCondition selectFrom = Select
            .builder()
            .select(columns)
            .from(entityTable)
            .leftOuterJoin(almaHistoryTable)
            .on(Column.create("alma_history_id", entityTable))
            .equals(Column.create("id", almaHistoryTable))
            .leftOuterJoin(meetingMasterTable)
            .on(Column.create("meeting_master_id", entityTable))
            .equals(Column.create("id", meetingMasterTable));
        // we do not support Criteria here for now as of
        // https://github.com/jhipster/generator-jhipster/issues/18269
        String select = entityManager.createSelect(selectFrom, AlmaAttendance.class, pageable, whereClause);
        return db.sql(select).map(this::process);
    }

    @Override
    public Flux<AlmaAttendance> findAll() {
        return findAllBy(null);
    }

    @Override
    public Mono<AlmaAttendance> findById(Long id) {
        Comparison whereClause = Conditions.isEqual(entityTable.column("id"), Conditions.just(id.toString()));
        return createQuery(null, whereClause).one();
    }

    @Override
    public Mono<AlmaAttendance> findOneWithEagerRelationships(Long id) {
        return findById(id);
    }

    @Override
    public Flux<AlmaAttendance> findAllWithEagerRelationships() {
        return findAll();
    }

    @Override
    public Flux<AlmaAttendance> findAllWithEagerRelationships(Pageable page) {
        return findAllBy(page);
    }

    private AlmaAttendance process(Row row, RowMetadata metadata) {
        AlmaAttendance entity = almaattendanceMapper.apply(row, "e");
        entity.setAlmaHistory(almahistoryMapper.apply(row, "almaHistory"));
        entity.setMeetingMaster(meetingmasterMapper.apply(row, "meetingMaster"));
        return entity;
    }

    @Override
    public <S extends AlmaAttendance> Mono<S> save(S entity) {
        return super.save(entity);
    }
}
