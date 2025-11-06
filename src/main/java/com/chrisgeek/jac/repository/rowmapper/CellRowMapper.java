package com.chrisgeek.jac.repository.rowmapper;

import com.chrisgeek.jac.domain.Cell;
import io.r2dbc.spi.Row;
import java.time.LocalDate;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;

/**
 * Converter between {@link Row} to {@link Cell}, with proper type conversions.
 */
@Service
public class CellRowMapper implements BiFunction<Row, String, Cell> {

    private final ColumnConverter converter;

    public CellRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link Cell} stored in the database.
     */
    @Override
    public Cell apply(Row row, String prefix) {
        Cell entity = new Cell();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setStartDate(converter.fromRow(row, prefix + "_start_date", LocalDate.class));
        entity.setDescription(converter.fromRow(row, prefix + "_description", String.class));
        entity.setCellTypeId(converter.fromRow(row, prefix + "_cell_type_id", Long.class));
        return entity;
    }
}
