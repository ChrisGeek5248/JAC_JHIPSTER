package com.chrisgeek.jac.repository.rowmapper;

import com.chrisgeek.jac.domain.AlmaHistory;
import io.r2dbc.spi.Row;
import java.time.LocalDate;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;

/**
 * Converter between {@link Row} to {@link AlmaHistory}, with proper type conversions.
 */
@Service
public class AlmaHistoryRowMapper implements BiFunction<Row, String, AlmaHistory> {

    private final ColumnConverter converter;

    public AlmaHistoryRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link AlmaHistory} stored in the database.
     */
    @Override
    public AlmaHistory apply(Row row, String prefix) {
        AlmaHistory entity = new AlmaHistory();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setFecha(converter.fromRow(row, prefix + "_fecha", LocalDate.class));
        entity.setFechafin(converter.fromRow(row, prefix + "_fechafin", LocalDate.class));
        entity.setSector(converter.fromRow(row, prefix + "_sector", Integer.class));
        entity.setCodigocelupaz(converter.fromRow(row, prefix + "_codigocelupaz", String.class));
        entity.setAlmaId(converter.fromRow(row, prefix + "_alma_id", Long.class));
        entity.setCellId(converter.fromRow(row, prefix + "_cell_id", Long.class));
        entity.setPrivilegeId(converter.fromRow(row, prefix + "_privilege_id", Long.class));
        return entity;
    }
}
