package com.chrisgeek.jac.repository;

import com.chrisgeek.jac.domain.Attendance;
import com.chrisgeek.jac.repository.rowmapper.AttendanceRowMapper;
import com.chrisgeek.jac.repository.rowmapper.MeetingMasterRowMapper;
import com.chrisgeek.jac.repository.rowmapper.MemberRowMapper;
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
 * Spring Data R2DBC custom repository implementation for the Attendance entity.
 */
@SuppressWarnings("unused")
class AttendanceRepositoryInternalImpl extends SimpleR2dbcRepository<Attendance, Long> implements AttendanceRepositoryInternal {

    private final DatabaseClient db;
    private final R2dbcEntityTemplate r2dbcEntityTemplate;
    private final EntityManager entityManager;

    private final MemberRowMapper memberMapper;
    private final MeetingMasterRowMapper meetingmasterMapper;
    private final AttendanceRowMapper attendanceMapper;

    private static final Table entityTable = Table.aliased("attendance", EntityManager.ENTITY_ALIAS);
    private static final Table memberTable = Table.aliased("member", "e_member");
    private static final Table meetingMasterTable = Table.aliased("meeting_master", "meetingMaster");

    public AttendanceRepositoryInternalImpl(
        R2dbcEntityTemplate template,
        EntityManager entityManager,
        MemberRowMapper memberMapper,
        MeetingMasterRowMapper meetingmasterMapper,
        AttendanceRowMapper attendanceMapper,
        R2dbcEntityOperations entityOperations,
        R2dbcConverter converter
    ) {
        super(
            new MappingRelationalEntityInformation(converter.getMappingContext().getRequiredPersistentEntity(Attendance.class)),
            entityOperations,
            converter
        );
        this.db = template.getDatabaseClient();
        this.r2dbcEntityTemplate = template;
        this.entityManager = entityManager;
        this.memberMapper = memberMapper;
        this.meetingmasterMapper = meetingmasterMapper;
        this.attendanceMapper = attendanceMapper;
    }

    @Override
    public Flux<Attendance> findAllBy(Pageable pageable) {
        return createQuery(pageable, null).all();
    }

    RowsFetchSpec<Attendance> createQuery(Pageable pageable, Condition whereClause) {
        List<Expression> columns = AttendanceSqlHelper.getColumns(entityTable, EntityManager.ENTITY_ALIAS);
        columns.addAll(MemberSqlHelper.getColumns(memberTable, "member"));
        columns.addAll(MeetingMasterSqlHelper.getColumns(meetingMasterTable, "meetingMaster"));
        SelectFromAndJoinCondition selectFrom = Select
            .builder()
            .select(columns)
            .from(entityTable)
            .leftOuterJoin(memberTable)
            .on(Column.create("member_id", entityTable))
            .equals(Column.create("id", memberTable))
            .leftOuterJoin(meetingMasterTable)
            .on(Column.create("meeting_master_id", entityTable))
            .equals(Column.create("id", meetingMasterTable));
        // we do not support Criteria here for now as of https://github.com/jhipster/generator-jhipster/issues/18269
        String select = entityManager.createSelect(selectFrom, Attendance.class, pageable, whereClause);
        return db.sql(select).map(this::process);
    }

    @Override
    public Flux<Attendance> findAll() {
        return findAllBy(null);
    }

    @Override
    public Mono<Attendance> findById(Long id) {
        Comparison whereClause = Conditions.isEqual(entityTable.column("id"), Conditions.just(id.toString()));
        return createQuery(null, whereClause).one();
    }

    @Override
    public Mono<Attendance> findOneWithEagerRelationships(Long id) {
        return findById(id);
    }

    @Override
    public Flux<Attendance> findAllWithEagerRelationships() {
        return findAll();
    }

    @Override
    public Flux<Attendance> findAllWithEagerRelationships(Pageable page) {
        return findAllBy(page);
    }

    private Attendance process(Row row, RowMetadata metadata) {
        Attendance entity = attendanceMapper.apply(row, "e");
        entity.setMember(memberMapper.apply(row, "member"));
        entity.setMeetingMaster(meetingmasterMapper.apply(row, "meetingMaster"));
        return entity;
    }

    @Override
    public <S extends Attendance> Mono<S> save(S entity) {
        return super.save(entity);
    }
}
