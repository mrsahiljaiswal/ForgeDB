package com.javadb.sql;

import java.util.ArrayList;
import java.util.List;

public class Parser {
    private final List<Token> tokens;
    private int current = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    /**
     * The main entry point. Looks at the first word to determine the command.
     */
    public AST.Statement parse() {
        if (match("SELECT")) return parseSelect();
        if (match("INSERT")) return parseInsert();

        throw new RuntimeException("Syntax Error: Unknown or unsupported command at '" + peek().getValue() + "'");
    }

    // --- Grammar Rules ---

    private AST.SelectStmt parseSelect() {
        // We already matched 'SELECT', now we expect '*'
        consume(Token.Type.SYMBOL, "*", "Expected '*' after SELECT");
        consume(Token.Type.KEYWORD, "FROM", "Expected 'FROM' after SELECT *");

        String tableName = consume(Token.Type.IDENTIFIER, null, "Expected table name").getValue();

        String whereColumn = null;
        Token whereValue = null;

        // Check if there is an optional WHERE clause
        if (match("WHERE")) {
            whereColumn = consume(Token.Type.IDENTIFIER, null, "Expected column name in WHERE clause").getValue();
            consume(Token.Type.SYMBOL, "=", "Only '=' is supported in WHERE clause right now");

            // The value can be a string or a number
            if (check(Token.Type.NUMBER) || check(Token.Type.STRING)) {
                whereValue = advance();
            } else {
                throw new RuntimeException("Syntax Error: Expected string or number after '='");
            }
        }

        consume(Token.Type.SYMBOL, ";", "Expected ';' at the end of the statement");

        return new AST.SelectStmt(tableName, whereColumn, whereValue);
    }

    private AST.InsertStmt parseInsert() {
        consume(Token.Type.KEYWORD, "INTO", "Expected 'INTO' after INSERT");
        String tableName = consume(Token.Type.IDENTIFIER, null, "Expected table name").getValue();

        consume(Token.Type.KEYWORD, "VALUES", "Expected 'VALUES' after table name");
        consume(Token.Type.SYMBOL, "(", "Expected '(' before values");

        List<Token> values = new ArrayList<>();

        // Loop to extract comma-separated values
        while (!check(Token.Type.SYMBOL) || !peek().getValue().equals(")")) {
            if (check(Token.Type.NUMBER) || check(Token.Type.STRING)) {
                values.add(advance());
            } else if (match(",")) {
                // Just skip commas
                continue;
            } else {
                throw new RuntimeException("Syntax Error: Invalid value in INSERT");
            }
        }

        consume(Token.Type.SYMBOL, ")", "Expected ')' after values");
        consume(Token.Type.SYMBOL, ";", "Expected ';' at the end of the statement");

        return new AST.InsertStmt(tableName, values);
    }

    // --- Helper Methods (The Core of Recursive-Descent) ---

    private boolean match(String expectedValue) {
        if (check(Token.Type.KEYWORD) && peek().getValue().equals(expectedValue)) {
            advance();
            return true;
        }
        if (check(Token.Type.SYMBOL) && peek().getValue().equals(expectedValue)) {
            advance();
            return true;
        }
        return false;
    }

    private Token consume(Token.Type expectedType, String expectedValue, String errorMessage) {
        if (check(expectedType)) {
            if (expectedValue == null || peek().getValue().equals(expectedValue)) {
                return advance();
            }
        }
        throw new RuntimeException("Syntax Error: " + errorMessage + " (Found '" + peek().getValue() + "')");
    }

    private boolean check(Token.Type type) {
        if (isAtEnd()) return false;
        return peek().getType() == type;
    }

    private Token advance() {
        if (!isAtEnd()) current++;
        return tokens.get(current - 1);
    }

    private Token peek() {
        return tokens.get(current);
    }

    private boolean isAtEnd() {
        return peek().getType() == Token.Type.EOF;
    }
}