package com.javadb;

import com.javadb.storage.DatabaseManager;
import com.javadb.sql.AST;
import com.javadb.sql.Executor;
import com.javadb.sql.Parser;
import com.javadb.sql.Token;
import com.javadb.sql.Tokenizer;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("==================================");
        System.out.println("      Starting ForgeDB v2.0       ");
        System.out.println("==================================");

        // 1. Boot up the Database Manager (which handles the System Catalog)
        DatabaseManager dbManager = new DatabaseManager();

        // 2. Initialize the Execution Layer with the Manager
        Executor executor = new Executor(dbManager);

        // 3. Start the Interactive Terminal
        Scanner scanner = new Scanner(System.in);
        System.out.println("System ready. Type your SQL commands (or 'exit' to quit).");

        while (true) {
            // Updated the prompt to match the new database name!
            System.out.print("\nforge> ");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("exit") || input.equalsIgnoreCase("quit")) {
                System.out.println("Flushing WAL to disk... Shutting down ForgeDB. Goodbye!");
                break;
            }

            if (input.isEmpty()) continue;

            try {
                // --- THE FORGEDB PIPELINE ---

                // Phase 1: Lexical Analysis (String -> Tokens)
                Tokenizer tokenizer = new Tokenizer(input);
                List<Token> tokens = tokenizer.tokenize();

                // Phase 2: Syntax Analysis (Tokens -> AST)
                Parser parser = new Parser(tokens);
                AST.Statement statement = parser.parse();

                // Phase 3: Execution (AST -> WAL & B-Tree / DB Manager)
                String result = executor.execute(statement);

                // Print the result back to the user
                System.out.println(result);

            } catch (Exception e) {
                // If the user types bad SQL, the Parser will throw a clean error here
                System.err.println(e.getMessage());
            }
        }

        scanner.close();
    }
}