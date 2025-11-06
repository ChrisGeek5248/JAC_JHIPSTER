package com.chrisgeek.jac.repository.rowmapper;

import com.chrisgeek.jac.domain.AlmaAttendance;
import io.r2dbc.spi.Row;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;

/**
 * Converter between {@link Row} to {@link AlmaAttendance}, with proper type conversions.
 */
@Service
public class AlmaAttendanceRowMapper implements BiFunction<Row, String, AlmaAttendance> {

    private final ColumnConverter converter;

    public AlmaAttendanceRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link AlmaAttendance} stored in the database.
     */
    @Override
    public AlmaAttendance apply(Row row, String prefix) {
        AlmaAttendance entity = new AlmaAttendance();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setPermiso(converter.fromRow(row, prefix + "_permiso", String.class));
        entity.setAsistio(converter.fromRow(row, prefix + "_asistio", Boolean.class));
        entity.setPrivilegio(converter.fromRow(row, prefix + "_privilegio", String.class));
        entity.setAlmaHistoryId(converter.fromRow(row, prefix + "_alma_history_id", Long.class));
        entity.setMeetingMasterId(converter.fromRow(row, prefix + "_meeting_master_id", Long.class));
        return entity;
    }
}
