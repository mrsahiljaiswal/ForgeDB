package com.javadb.sql;

import java.util.List;

public class AST {

    // Base interface for all SQL statements
    public interface Statement {}

    // Represents: INSERT INTO <table> VALUES (<val1>, <val2>...);
    public static class InsertStmt implements Statement {
        public final String tableName;
        public final List<Token> values;

        public InsertStmt(String tableName, List<Token> values) {
            this.tableName = tableName;
            this.values = values;
        }
    }

    // Represents: SELECT * FROM <table> WHERE <column> = <value>;
    public static class SelectStmt implements Statement {
        public final String tableName;
        public final String whereColumn;
        public final Token whereValue;

        public SelectStmt(String tableName, String whereColumn, Token whereValue) {
            this.tableName = tableName;
            this.whereColumn = whereColumn;
            this.whereValue = whereValue;
        }
    }
}