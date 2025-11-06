package com.chrisgeek.jac.repository.rowmapper;

import com.chrisgeek.jac.domain.Alma;
import io.r2dbc.spi.Row;
import java.time.LocalDate;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;

/**
 * Converter between {@link Row} to {@link Alma}, with proper type conversions.
 */
@Service
public class AlmaRowMapper implements BiFunction<Row, String, Alma> {

    private final ColumnConverter converter;

    public AlmaRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link Alma} stored in the database.
     */
    @Override
    public Alma apply(Row row, String prefix) {
        Alma entity = new Alma();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setName(converter.fromRow(row, prefix + "_name", String.class));
        entity.setEmail(converter.fromRow(row, prefix + "_email", String.class));
        entity.setPhone(converter.fromRow(row, prefix + "_phone", String.class));
        entity.setDepartment(converter.fromRow(row, prefix + "_department", String.class));
        entity.setMunicipality(converter.fromRow(row, prefix + "_municipality", String.class));
        entity.setColony(converter.fromRow(row, prefix + "_colony", String.class));
        entity.setDescription(converter.fromRow(row, prefix + "_description", String.class));
        entity.setFotoContentType(converter.fromRow(row, prefix + "_foto_content_type", String.class));
        entity.setFoto(converter.fromRow(row, prefix + "_foto", byte[].class));
        entity.setBlobformat(converter.fromRow(row, prefix + "_blobformat", String.class));
        entity.setDatebirth(converter.fromRow(row, prefix + "_datebirth", LocalDate.class));
        entity.setSocial(converter.fromRow(row, prefix + "_social", String.class));
        entity.setDocument(converter.fromRow(row, prefix + "_document", String.class));
        entity.setOcupation(converter.fromRow(row, prefix + "_ocupation", String.class));
        entity.setMemberSince(converter.fromRow(row, prefix + "_member_since", LocalDate.class));
        return entity;
    }
}
