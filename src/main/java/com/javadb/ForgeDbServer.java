package com.javadb;

import com.javadb.storage.DatabaseManager;
import com.javadb.sql.Executor;
import com.javadb.sql.Parser;
import com.javadb.sql.Tokenizer;
import com.javadb.sql.AST;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class ForgeDbServer {

    private static final int PORT = 5432;

    public static void main(String[] args) {
        // 1. Boot up the Database Manager (which handles the System Catalog)
        System.out.println("Booting ForgeDB Engine...");
        DatabaseManager dbManager = new DatabaseManager();

        // 2. Initialize the Execution Layer with the Manager
        Executor sharedExecutor = new Executor(dbManager);

        // 3. Start the TCP Network Listener
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("ForgeDB is online and listening on port " + PORT);

            // 4. Infinite loop to accept connections
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New connection from: " + clientSocket.getInetAddress());

                // Hand the client off to a new background thread so the server doesn't freeze
                new Thread(new ClientHandler(clientSocket, sharedExecutor)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // --- The Background Thread for each connection ---
    private static class ClientHandler implements Runnable {
        private final Socket socket;
        private final Executor executor;

        public ClientHandler(Socket socket, Executor executor) {
            this.socket = socket;
            this.executor = executor;
        }

        @Override
        public void run() {
            try (
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
            ) {
                out.println("Connected to ForgeDB. Ready for queries.");

                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    if (inputLine.trim().equalsIgnoreCase("exit")) break;

                    try {
                        // Pass the network string into your database pipeline
                        Tokenizer tokenizer = new Tokenizer(inputLine);
                        Parser parser = new Parser(tokenizer.tokenize());
                        AST.Statement stmt = parser.parse();

                        String result = executor.execute(stmt);
                        out.println(result); // Send result back over the network
                    } catch (Exception e) {
                        out.println("Error: " + e.getMessage());
                    }
                }
            } catch (IOException e) {
                System.out.println("Client disconnected.");
            }
        }
    }
}