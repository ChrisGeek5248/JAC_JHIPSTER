package com.chrisgeek.jac.repository.rowmapper;

import com.chrisgeek.jac.domain.UserPermission;
import io.r2dbc.spi.Row;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;

/**
 * Converter between {@link Row} to {@link UserPermission}, with proper type conversions.
 */
@Service
public class UserPermissionRowMapper implements BiFunction<Row, String, UserPermission> {

    private final ColumnConverter converter;

    public UserPermissionRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link UserPermission} stored in the database.
     */
    @Override
    public UserPermission apply(Row row, String prefix) {
        UserPermission entity = new UserPermission();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setCodigocelupaz(converter.fromRow(row, prefix + "_codigocelupaz", String.class));
        entity.setUserId(converter.fromRow(row, prefix + "_user_id", Long.class));
        return entity;
    }
}
