package com.chrisgeek.jac.repository;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.relational.core.sql.Column;
import org.springframework.data.relational.core.sql.Expression;
import org.springframework.data.relational.core.sql.Table;

public class MemberSqlHelper {

    public static List<Expression> getColumns(Table table, String columnPrefix) {
        List<Expression> columns = new ArrayList<>();
        columns.add(Column.aliased("id", table, columnPrefix + "_id"));
        columns.add(Column.aliased("name", table, columnPrefix + "_name"));
        columns.add(Column.aliased("email", table, columnPrefix + "_email"));
        columns.add(Column.aliased("phone", table, columnPrefix + "_phone"));
        columns.add(Column.aliased("department", table, columnPrefix + "_department"));
        columns.add(Column.aliased("municipality", table, columnPrefix + "_municipality"));
        columns.add(Column.aliased("colony", table, columnPrefix + "_colony"));
        columns.add(Column.aliased("datebirth", table, columnPrefix + "_datebirth"));
        columns.add(Column.aliased("codigocelupaz", table, columnPrefix + "_codigocelupaz"));

        return columns;
    }
}
