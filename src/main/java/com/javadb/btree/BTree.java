package com.javadb.btree;

import java.util.HashMap;
import java.util.Map;

public class BTree {

    private BTreeNode root;

    // A quick in-memory mock of our Hard Drive so the Terminal Demo works
    private Map<Integer, BTreeNode> diskMock = new HashMap<>();

    public BTree(BTreeNode root) {
        this.root = root;
        saveNodeToDisk(root); // Save the initial root to our mock disk
    }

    // ==========================================
    // 1. SEARCH LOGIC
    // ==========================================

    public byte[] search(int targetKey) {
        return searchRecursive(root, targetKey);
    }

    private byte[] searchRecursive(BTreeNode currentNode, int targetKey) {
        int i = 0;

        while (i < currentNode.getKeys().size() && targetKey > currentNode.getKeys().get(i)) {
            i++;
        }

        if (i < currentNode.getKeys().size() && currentNode.getKeys().get(i) == targetKey) {
            if (currentNode.isLeaf()) {
                return currentNode.getRowValues().get(i);
            }
        }

        if (currentNode.isLeaf()) {
            return null;
        }

        int childPageId = currentNode.getChildrenPageIds().get(i);
        BTreeNode childNode = fetchNodeFromDisk(childPageId);

        return searchRecursive(childNode, targetKey);
    }

    // ==========================================
    // 2. INSERT & SPLIT LOGIC
    // ==========================================

    public void insert(int key, byte[] rowData) {
        if (root.isFull()) {
            BTreeNode newRoot = new BTreeNode(generateNewPageId(), false);
            newRoot.getChildrenPageIds().add(root.getPageId());

            splitNode(newRoot, 0, root);

            this.root = newRoot;
            saveNodeToDisk(newRoot);
        }

        insertNonFull(root, key, rowData);
    }

    /**
     * THE MISSING METHOD:
     * Routes down the tree and inserts data into a node we already know has space.
     */
    private void insertNonFull(BTreeNode currentNode, int key, byte[] rowData) {
        int i = currentNode.getKeys().size() - 1;

        if (currentNode.isLeaf()) {
            // Find the correct spot in the sorted leaf node
            while (i >= 0 && currentNode.getKeys().get(i) > key) {
                i--;
            }
            // Insert the key and the actual data
            currentNode.getKeys().add(i + 1, key);
            currentNode.getRowValues().add(i + 1, rowData);
            saveNodeToDisk(currentNode);
        } else {
            // Route down to the correct child
            while (i >= 0 && currentNode.getKeys().get(i) > key) {
                i--;
            }
            i++; // This is the index of the child pointer

            BTreeNode child = fetchNodeFromDisk(currentNode.getChildrenPageIds().get(i));

            // If the child is full, split it before we route down into it
            if (child.isFull()) {
                splitNode(currentNode, i, child);

                // After splitting, the middle key moved up. We have to decide
                // if we are going down the left child or the new right child.
                if (key > currentNode.getKeys().get(i)) {
                    i++;
                    child = fetchNodeFromDisk(currentNode.getChildrenPageIds().get(i));
                }
            }
            insertNonFull(child, key, rowData);
        }
    }

    private void splitNode(BTreeNode parentNode, int childIndex, BTreeNode nodeToSplit) {
        BTreeNode newSibling = new BTreeNode(generateNewPageId(), nodeToSplit.isLeaf());

        int middleIndex = nodeToSplit.getKeys().size() / 2;
        int middleKey = nodeToSplit.getKeys().get(middleIndex);

        // B+Tree Logic: Leaves copy the key up, Internal nodes push the key up
        if (nodeToSplit.isLeaf()) {
            transferRightHalf(nodeToSplit, newSibling, middleIndex);
        } else {
            transferRightHalf(nodeToSplit, newSibling, middleIndex + 1);
            nodeToSplit.getKeys().remove(middleIndex);
        }

        parentNode.getKeys().add(childIndex, middleKey);
        parentNode.getChildrenPageIds().add(childIndex + 1, newSibling.getPageId());

        // Save all changes to disk
        saveNodeToDisk(parentNode);
        saveNodeToDisk(nodeToSplit);
        saveNodeToDisk(newSibling);
    }

    // Helper to move keys/data to a sibling node
    private void transferRightHalf(BTreeNode source, BTreeNode destination, int startIndex) {
        while (source.getKeys().size() > startIndex) {
            destination.getKeys().add(source.getKeys().remove(startIndex));

            if (source.isLeaf()) {
                destination.getRowValues().add(source.getRowValues().remove(startIndex));
            } else {
                destination.getChildrenPageIds().add(source.getChildrenPageIds().remove(startIndex));
            }
        }
    }

    // ==========================================
    // 3. DISK MOCK HELPERS (For testing)
    // ==========================================

    private BTreeNode fetchNodeFromDisk(int pageId) {
        return diskMock.get(pageId);
    }

    private void saveNodeToDisk(BTreeNode node) {
        diskMock.put(node.getPageId(), node);
    }

    private int generateNewPageId() {
        return diskMock.size() + 1;
    }
}