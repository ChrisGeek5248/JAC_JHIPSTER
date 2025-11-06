package com.chrisgeek.jac.repository.rowmapper;

import com.chrisgeek.jac.domain.Attendance;
import io.r2dbc.spi.Row;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;

/**
 * Converter between {@link Row} to {@link Attendance}, with proper type conversions.
 */
@Service
public class AttendanceRowMapper implements BiFunction<Row, String, Attendance> {

    private final ColumnConverter converter;

    public AttendanceRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link Attendance} stored in the database.
     */
    @Override
    public Attendance apply(Row row, String prefix) {
        Attendance entity = new Attendance();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setIsNew(converter.fromRow(row, prefix + "_is_new", Boolean.class));
        entity.setMemberId(converter.fromRow(row, prefix + "_member_id", Long.class));
        entity.setMeetingMasterId(converter.fromRow(row, prefix + "_meeting_master_id", Long.class));
        return entity;
    }
}
