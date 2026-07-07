package com.javadb.sql;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Tokenizer {

    // The exact keywords ForgeDB recognizes
    // Added INT and VARCHAR to the known keywords
    private static final Set<String> KEYWORDS = Set.of(
            "SELECT", "FROM", "WHERE", "INSERT", "INTO", "VALUES", "DELETE",
            "CREATE", "TABLE", "INT", "VARCHAR"
    );

    private final String input;
    private int pos = 0; // Our pointer tracking where we are in the string

    public Tokenizer(String input) {
        this.input = input;
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();

        while (pos < input.length()) {
            char c = input.charAt(pos);

            if (Character.isWhitespace(c)) {
                pos++; // Completely ignore spaces, tabs, and newlines
            }
            else if (isSymbol(c)) {
                tokens.add(new Token(Token.Type.SYMBOL, String.valueOf(c)));
                pos++;
            }
            else if (Character.isDigit(c)) {
                tokens.add(new Token(Token.Type.NUMBER, readNumber()));
            }
            else if (c == '\'') {
                tokens.add(new Token(Token.Type.STRING, readString()));
            }
            else if (Character.isLetter(c)) {
                String word = readWord();
                // Check if the word is a SQL Keyword or just a table/column name
                if (KEYWORDS.contains(word.toUpperCase())) {
                    tokens.add(new Token(Token.Type.KEYWORD, word.toUpperCase()));
                } else {
                    tokens.add(new Token(Token.Type.IDENTIFIER, word));
                }
            }
            else {
                throw new RuntimeException("Syntax Error: Unknown character '" + c + "'");
            }
        }

        tokens.add(new Token(Token.Type.EOF, ""));
        return tokens;
    }

    private boolean isSymbol(char c) {
        return c == '*' || c == '=' || c == ',' || c == '(' || c == ')' || c == ';';
    }

    private String readNumber() {
        StringBuilder sb = new StringBuilder();
        while (pos < input.length() && Character.isDigit(input.charAt(pos))) {
            sb.append(input.charAt(pos++));
        }
        return sb.toString();
    }

    private String readWord() {
        StringBuilder sb = new StringBuilder();
        while (pos < input.length() && Character.isLetterOrDigit(input.charAt(pos))) {
            sb.append(input.charAt(pos++));
        }
        return sb.toString();
    }

    private String readString() {
        StringBuilder sb = new StringBuilder();
        pos++; // Skip the opening single quote
        while (pos < input.length() && input.charAt(pos) != '\'') {
            sb.append(input.charAt(pos++));
        }
        pos++; // Skip the closing single quote
        return sb.toString();
    }
}