package com.javadb.sql;

public class Token {

    // The exact categories of tokens ForgeDB supports
    public enum Type {
        KEYWORD,    // SELECT, FROM, WHERE, INSERT
        IDENTIFIER, // Table names or column names (e.g., 'users', 'id')
        NUMBER,     // 1, 99, 450
        STRING,     // 'Zack', 'Asha'
        SYMBOL,     // *, =, ,, (, ), ;
        EOF         // End Of File (tells the parser to stop)
    }

    private final Type type;
    private final String value;

    public Token(Type type, String value) {
        this.type = type;
        this.value = value;
    }

    public Type getType() { return type; }
    public String getValue() { return value; }

    @Override
    public String toString() {
        return String.format("[%s: %s]", type, value);
    }
}