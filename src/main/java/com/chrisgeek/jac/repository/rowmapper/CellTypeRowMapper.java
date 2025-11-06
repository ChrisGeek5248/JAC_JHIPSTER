package com.chrisgeek.jac.repository.rowmapper;

import com.chrisgeek.jac.domain.CellType;
import io.r2dbc.spi.Row;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;

/**
 * Converter between {@link Row} to {@link CellType}, with proper type conversions.
 */
@Service
public class CellTypeRowMapper implements BiFunction<Row, String, CellType> {

    private final ColumnConverter converter;

    public CellTypeRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link CellType} stored in the database.
     */
    @Override
    public CellType apply(Row row, String prefix) {
        CellType entity = new CellType();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setName(converter.fromRow(row, prefix + "_name", String.class));
        return entity;
    }
}
