package com.chrisgeek.jac.repository;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.relational.core.sql.Column;
import org.springframework.data.relational.core.sql.Expression;
import org.springframework.data.relational.core.sql.Table;

public class AlmaAttendanceSqlHelper {

    public static List<Expression> getColumns(Table table, String columnPrefix) {
        List<Expression> columns = new ArrayList<>();
        columns.add(Column.aliased("id", table, columnPrefix + "_id"));
        columns.add(Column.aliased("permiso", table, columnPrefix + "_permiso"));
        columns.add(Column.aliased("asistio", table, columnPrefix + "_asistio"));
        columns.add(Column.aliased("privilegio", table, columnPrefix + "_privilegio"));

        columns.add(Column.aliased("alma_history_id", table, columnPrefix + "_alma_history_id"));
        columns.add(Column.aliased("meeting_master_id", table, columnPrefix + "_meeting_master_id"));
        return columns;
    }
}
