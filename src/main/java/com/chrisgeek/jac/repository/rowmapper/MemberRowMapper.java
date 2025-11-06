package com.chrisgeek.jac.repository.rowmapper;

import com.chrisgeek.jac.domain.Member;
import io.r2dbc.spi.Row;
import java.time.LocalDate;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;

/**
 * Converter between {@link Row} to {@link Member}, with proper type conversions.
 */
@Service
public class MemberRowMapper implements BiFunction<Row, String, Member> {

    private final ColumnConverter converter;

    public MemberRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link Member} stored in the database.
     */
    @Override
    public Member apply(Row row, String prefix) {
        Member entity = new Member();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setName(converter.fromRow(row, prefix + "_name", String.class));
        entity.setEmail(converter.fromRow(row, prefix + "_email", String.class));
        entity.setPhone(converter.fromRow(row, prefix + "_phone", String.class));
        entity.setDepartment(converter.fromRow(row, prefix + "_department", String.class));
        entity.setMunicipality(converter.fromRow(row, prefix + "_municipality", String.class));
        entity.setColony(converter.fromRow(row, prefix + "_colony", String.class));
        entity.setDatebirth(converter.fromRow(row, prefix + "_datebirth", LocalDate.class));
        entity.setCodigocelupaz(converter.fromRow(row, prefix + "_codigocelupaz", String.class));
        return entity;
    }
}
