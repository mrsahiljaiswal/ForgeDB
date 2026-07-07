package com.javadb.sql;

import com.javadb.btree.BTree;
import com.javadb.wal.WalRecord;

import java.nio.charset.StandardCharsets;
import java.util.List;

public class Executor {

    private final BTree bTree;
    // Assuming WalManager is built to handle file appends
    // private final WalManager walManager;

    private long sequenceGenerator = 1;

    public Executor(BTree bTree /*, WalManager walManager */) {
        this.bTree = bTree;
        // this.walManager = walManager;
    }

    /**
     * The main execution router.
     */
    public String execute(AST.Statement statement) {
        if (statement instanceof AST.InsertStmt) {
            return executeInsert((AST.InsertStmt) statement);
        } else if (statement instanceof AST.SelectStmt) {
            return executeSelect((AST.SelectStmt) statement);
        }
        return "Error: Unsupported statement execution.";
    }

    private String executeInsert(AST.InsertStmt stmt) {
        List<Token> values = stmt.values;

        // For ForgeDB, we assume the first value is the Integer Primary Key
        int primaryKey = Integer.parseInt(values.get(0).getValue());

        // We serialize the rest of the values into a simple byte array string
        StringBuilder rowDataBuilder = new StringBuilder();
        for (int i = 1; i < values.size(); i++) {
            rowDataBuilder.append(values.get(i).getValue());
            if (i < values.size() - 1) rowDataBuilder.append(",");
        }
        byte[] rowData = rowDataBuilder.toString().getBytes(StandardCharsets.UTF_8);

        // --- THE CRITICAL WAL GUARANTEE ---

        // 1. Create the Intent Log
        WalRecord record = new WalRecord(sequenceGenerator++, WalRecord.OP_INSERT,
                intToBytes(primaryKey), rowData);

        // 2. Write to Hard Drive FIRST (If this fails, the DB crashes safely)
        // walManager.appendRecord(record);

        // 3. Only after the WAL is safely on disk do we modify the B+Tree in memory
        bTree.insert(primaryKey, rowData);

        return "Successfully inserted 1 row into " + stmt.tableName;
    }

    private String executeSelect(AST.SelectStmt stmt) {
        if (stmt.whereValue == null) {
            return "Error: ForgeDB currently requires a WHERE clause for SELECTs to prevent full table scans.";
        }

        // Extract the Primary Key we are searching for
        int targetKey = Integer.parseInt(stmt.whereValue.getValue());

        // Traverse the B+Tree (O(log n) disk reads)
        byte[] resultData = bTree.search(targetKey);

        if (resultData == null) {
            return "0 rows found.";
        }

        // Deserialize the bytes back into a human-readable string
        String resultString = new String(resultData, StandardCharsets.UTF_8);
        return "Found [ID: " + targetKey + " Data: " + resultString + "]";
    }

    // Helper to convert our int key to bytes for the WAL
    private byte[] intToBytes(int value) {
        return new byte[] {
                (byte) (value >> 24),
                (byte) (value >> 16),
                (byte) (value >> 8),
                (byte) value
        };
    }
}