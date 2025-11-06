package com.chrisgeek.jac.repository;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.relational.core.sql.Column;
import org.springframework.data.relational.core.sql.Expression;
import org.springframework.data.relational.core.sql.Table;

public class AlmaHistorySqlHelper {

    public static List<Expression> getColumns(Table table, String columnPrefix) {
        List<Expression> columns = new ArrayList<>();
        columns.add(Column.aliased("id", table, columnPrefix + "_id"));
        columns.add(Column.aliased("fecha", table, columnPrefix + "_fecha"));
        columns.add(Column.aliased("fechafin", table, columnPrefix + "_fechafin"));
        columns.add(Column.aliased("sector", table, columnPrefix + "_sector"));
        columns.add(Column.aliased("codigocelupaz", table, columnPrefix + "_codigocelupaz"));

        columns.add(Column.aliased("alma_id", table, columnPrefix + "_alma_id"));
        columns.add(Column.aliased("cell_id", table, columnPrefix + "_cell_id"));
        columns.add(Column.aliased("privilege_id", table, columnPrefix + "_privilege_id"));
        return columns;
    }
}
