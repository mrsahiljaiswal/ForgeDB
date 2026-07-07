package com.javadb.btree;

import java.util.ArrayList;
import java.util.List;

public class BTreeNode {
    // The ID of the 4KB page on disk where this node is saved
    private int pageId;

    // Is this a Leaf Node (holds data) or an Internal Node (holds child pointers)?
    private boolean isLeaf;

    // The routing keys (e.g., the Primary Key IDs of the rows)
    private List<Integer> keys;

    // If isLeaf == false, this holds the Page IDs of the child nodes
    private List<Integer> childrenPageIds;

    // If isLeaf == true, this holds the actual serialized row data
    private List<byte[]> rowValues;

    public BTreeNode(int pageId, boolean isLeaf) {
        this.pageId = pageId;
        this.isLeaf = isLeaf;
        this.keys = new ArrayList<>();
        this.childrenPageIds = new ArrayList<>();
        this.rowValues = new ArrayList<>();
    }

    // --- Getters ---
    public int getPageId() { return pageId; }
    public boolean isLeaf() { return isLeaf; }
    public List<Integer> getKeys() { return keys; }
    public List<Integer> getChildrenPageIds() { return childrenPageIds; }
    public List<byte[]> getRowValues() { return rowValues; }

    /**
     * Helper method for the interview:
     * A B-Tree node is considered "Full" if adding one more key would exceed
     * the capacity of our 4KB SlottedPage.
     * * For now, to make testing easy and force splits to happen quickly,
     * we will artificially limit our nodes to a maximum of 3 keys.
     */
    public boolean isFull() {
        int MAX_KEYS = 3;
        return keys.size() >= MAX_KEYS;
    }
}