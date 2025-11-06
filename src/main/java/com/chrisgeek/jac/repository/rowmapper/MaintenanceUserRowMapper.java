package com.chrisgeek.jac.repository.rowmapper;

import com.chrisgeek.jac.domain.MaintenanceUser;
import io.r2dbc.spi.Row;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;

/**
 * Converter between {@link Row} to {@link MaintenanceUser}, with proper type conversions.
 */
@Service
public class MaintenanceUserRowMapper implements BiFunction<Row, String, MaintenanceUser> {

    private final ColumnConverter converter;

    public MaintenanceUserRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link MaintenanceUser} stored in the database.
     */
    @Override
    public MaintenanceUser apply(Row row, String prefix) {
        MaintenanceUser entity = new MaintenanceUser();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setLogin(converter.fromRow(row, prefix + "_login", String.class));
        entity.setCodigocelupaz(converter.fromRow(row, prefix + "_codigocelupaz", String.class));
        return entity;
    }
}
