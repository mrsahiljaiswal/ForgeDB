package com.javadb.storage;

import com.javadb.btree.BTree;
import com.javadb.btree.BTreeNode;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class DatabaseManager {

    // The RAM registry of active tables
    private final Map<String, BTree> activeTables = new HashMap<>();

    // The System Catalog
    private final BTree systemCatalog;

    public DatabaseManager() {
        // BOOTSTRAPPING: We hardcode Page ID 0 as the Root of our System Catalog.
        // ForgeDB will always know exactly where to find its metadata.
        this.systemCatalog = new BTree(new BTreeNode(0, true));

        // Register the catalog itself so we can technically query it!
        this.activeTables.put("_forge_metadata", systemCatalog);
    }

    /**
     * Executes the backend logic for: CREATE TABLE <tableName>;
     */
    public void createTable(String tableName) {
        if (activeTables.containsKey(tableName)) {
            throw new RuntimeException("Execution Error: Table '" + tableName + "' already exists.");
        }

        // 1. Allocate a new physical B+Tree for this table
        int newRootPageId = generateUniqueFileId();
        BTree newTableTree = new BTree(new BTreeNode(newRootPageId, true));

        // 2. Load it into our active RAM registry
        activeTables.put(tableName, newTableTree);

        // 3. Persist this new table to the hard drive via the System Catalog
        // We use a simple hash of the table name as the Primary Key for the catalog
        int catalogKey = Math.abs(tableName.hashCode());
        byte[] catalogData = tableName.getBytes(StandardCharsets.UTF_8);

        systemCatalog.insert(catalogKey, catalogData);
    }

    /**
     * Used by the Executor to route queries to the correct B+Tree.
     */
    public BTree getTable(String tableName) {
        BTree targetTable = activeTables.get(tableName);
        if (targetTable == null) {
            throw new RuntimeException("Execution Error: Table '" + tableName + "' does not exist.");
        }
        return targetTable;
    }

    // Simulates allocating a new file on the OS
    private int generateUniqueFileId() {
        return (int) (Math.random() * 10000) + 1000;
    }
}