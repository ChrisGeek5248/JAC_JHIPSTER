package com.chrisgeek.jac.repository.rowmapper;

import com.chrisgeek.jac.domain.Privilege;
import io.r2dbc.spi.Row;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;

/**
 * Converter between {@link Row} to {@link Privilege}, with proper type conversions.
 */
@Service
public class PrivilegeRowMapper implements BiFunction<Row, String, Privilege> {

    private final ColumnConverter converter;

    public PrivilegeRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link Privilege} stored in the database.
     */
    @Override
    public Privilege apply(Row row, String prefix) {
        Privilege entity = new Privilege();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setName(converter.fromRow(row, prefix + "_name", String.class));
        return entity;
    }
}
