package com.chrisgeek.jac.repository;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.relational.core.sql.Column;
import org.springframework.data.relational.core.sql.Expression;
import org.springframework.data.relational.core.sql.Table;

public class MeetingMasterSqlHelper {

    public static List<Expression> getColumns(Table table, String columnPrefix) {
        List<Expression> columns = new ArrayList<>();
        columns.add(Column.aliased("id", table, columnPrefix + "_id"));
        columns.add(Column.aliased("datemeeting", table, columnPrefix + "_datemeeting"));
        columns.add(Column.aliased("ofrenda", table, columnPrefix + "_ofrenda"));
        columns.add(Column.aliased("visitacor", table, columnPrefix + "_visitacor"));
        columns.add(Column.aliased("visitatu", table, columnPrefix + "_visitatu"));
        columns.add(Column.aliased("realizada", table, columnPrefix + "_realizada"));
        columns.add(Column.aliased("note", table, columnPrefix + "_note"));
        columns.add(Column.aliased("doneby", table, columnPrefix + "_doneby"));
        columns.add(Column.aliased("foto", table, columnPrefix + "_foto"));
        columns.add(Column.aliased("foto_content_type", table, columnPrefix + "_foto_content_type"));
        columns.add(Column.aliased("evento", table, columnPrefix + "_evento"));
        columns.add(Column.aliased("tema", table, columnPrefix + "_tema"));

        return columns;
    }
}
