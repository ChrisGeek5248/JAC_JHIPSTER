package com.chrisgeek.jac.repository.rowmapper;

import com.chrisgeek.jac.domain.MeetingMaster;
import io.r2dbc.spi.Row;
import java.time.LocalDate;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;

/**
 * Converter between {@link Row} to {@link MeetingMaster}, with proper type conversions.
 */
@Service
public class MeetingMasterRowMapper implements BiFunction<Row, String, MeetingMaster> {

    private final ColumnConverter converter;

    public MeetingMasterRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link MeetingMaster} stored in the database.
     */
    @Override
    public MeetingMaster apply(Row row, String prefix) {
        MeetingMaster entity = new MeetingMaster();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setDatemeeting(converter.fromRow(row, prefix + "_datemeeting", LocalDate.class));
        entity.setOfrenda(converter.fromRow(row, prefix + "_ofrenda", Double.class));
        entity.setVisitacor(converter.fromRow(row, prefix + "_visitacor", Boolean.class));
        entity.setVisitatu(converter.fromRow(row, prefix + "_visitatu", Boolean.class));
        entity.setRealizada(converter.fromRow(row, prefix + "_realizada", Boolean.class));
        entity.setNote(converter.fromRow(row, prefix + "_note", String.class));
        entity.setDoneby(converter.fromRow(row, prefix + "_doneby", String.class));
        entity.setFotoContentType(converter.fromRow(row, prefix + "_foto_content_type", String.class));
        entity.setFoto(converter.fromRow(row, prefix + "_foto", byte[].class));
        entity.setEvento(converter.fromRow(row, prefix + "_evento", Boolean.class));
        entity.setTema(converter.fromRow(row, prefix + "_tema", String.class));
        return entity;
    }
}
