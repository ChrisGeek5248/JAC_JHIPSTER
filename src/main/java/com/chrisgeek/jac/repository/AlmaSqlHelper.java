package com.chrisgeek.jac.repository;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.relational.core.sql.Column;
import org.springframework.data.relational.core.sql.Expression;
import org.springframework.data.relational.core.sql.Table;

public class AlmaSqlHelper {

    public static List<Expression> getColumns(Table table, String columnPrefix) {
        List<Expression> columns = new ArrayList<>();
        columns.add(Column.aliased("id", table, columnPrefix + "_id"));
        columns.add(Column.aliased("name", table, columnPrefix + "_name"));
        columns.add(Column.aliased("email", table, columnPrefix + "_email"));
        columns.add(Column.aliased("phone", table, columnPrefix + "_phone"));
        columns.add(Column.aliased("department", table, columnPrefix + "_department"));
        columns.add(Column.aliased("municipality", table, columnPrefix + "_municipality"));
        columns.add(Column.aliased("colony", table, columnPrefix + "_colony"));
        columns.add(Column.aliased("description", table, columnPrefix + "_description"));
        columns.add(Column.aliased("foto", table, columnPrefix + "_foto"));
        columns.add(Column.aliased("foto_content_type", table, columnPrefix + "_foto_content_type"));
        columns.add(Column.aliased("blobformat", table, columnPrefix + "_blobformat"));
        columns.add(Column.aliased("datebirth", table, columnPrefix + "_datebirth"));
        columns.add(Column.aliased("social", table, columnPrefix + "_social"));
        columns.add(Column.aliased("document", table, columnPrefix + "_document"));
        columns.add(Column.aliased("ocupation", table, columnPrefix + "_ocupation"));
        columns.add(Column.aliased("member_since", table, columnPrefix + "_member_since"));

        return columns;
    }
}
