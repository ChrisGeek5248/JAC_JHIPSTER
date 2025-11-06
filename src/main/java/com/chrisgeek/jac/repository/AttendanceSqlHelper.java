package com.chrisgeek.jac.repository;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.relational.core.sql.Column;
import org.springframework.data.relational.core.sql.Expression;
import org.springframework.data.relational.core.sql.Table;

public class AttendanceSqlHelper {

    public static List<Expression> getColumns(Table table, String columnPrefix) {
        List<Expression> columns = new ArrayList<>();
        columns.add(Column.aliased("id", table, columnPrefix + "_id"));
        columns.add(Column.aliased("is_new", table, columnPrefix + "_is_new"));

        columns.add(Column.aliased("member_id", table, columnPrefix + "_member_id"));
        columns.add(Column.aliased("meeting_master_id", table, columnPrefix + "_meeting_master_id"));
        return columns;
    }
}
