package com.javadb.storage;
import java.nio.ByteBuffer;

public class SlottedPage {
    public static final int PAGE_SIZE = 4096;
    public static final int HEADER_SIZE = 12; // 1+2+4+4 bytes (with 1 byte padding for alignment if needed, let's stick to 12)
    public static final int SLOT_SIZE = 6;    // 4 bytes for offset, 2 bytes for length

    private final byte[] pageData;
    private final ByteBuffer buffer;

    // Constructor: Takes a raw 4KB array from your PageManager
    public SlottedPage(byte[] rawData) {
        if (rawData.length != PAGE_SIZE) {
            throw new IllegalArgumentException("Page must be exactly 4096 bytes");
        }
        this.pageData = rawData;
        this.buffer = ByteBuffer.wrap(pageData);

        // If this is a brand new, empty page (record count is 0 and free space pointer is 0)
        // We need to initialize the header.
        if (getRecordCount() == 0 && getFreeSpacePointer() == 0) {
            setFreeSpacePointer(PAGE_SIZE); // Free space starts at the very bottom (4096)
            setRecordCount((short) 0);
        }
    }

    // --- HEADER GETTERS & SETTERS ---

    public short getRecordCount() {
        return buffer.getShort(1); // Offset 1 (assuming offset 0 is a 1-byte page type)
    }

    private void setRecordCount(short count) {
        buffer.putShort(1, count);
    }

    public int getFreeSpacePointer() {
        return buffer.getInt(3); // Offset 3
    }

    private void setFreeSpacePointer(int pointer) {
        buffer.putInt(3, pointer);
    }

    // --- INSERTION LOGIC ---

    /**
     * Attempts to insert a row into this page.
     * Returns true if successful, false if the page is out of space.
     */
    public boolean insertRecord(byte[] recordData) {
        short recordCount = getRecordCount();
        int freeSpacePtr = getFreeSpacePointer();

        // 1. Calculate space requirements
        // We need room for the data itself, PLUS a new 6-byte slot at the top
        int spaceNeeded = recordData.length + SLOT_SIZE;

        // Where does the slot array currently end?
        int slotArrayEnd = HEADER_SIZE + (recordCount * SLOT_SIZE);

        // 2. Check if we have enough room between the slots and the data
        int availableSpace = freeSpacePtr - slotArrayEnd;
        if (availableSpace < spaceNeeded) {
            return false; // PAGE IS FULL! (This will trigger a B-Tree Split later)
        }

        // 3. Update the Free Space Pointer (move it UP)
        int newFreeSpacePtr = freeSpacePtr - recordData.length;
        setFreeSpacePointer(newFreeSpacePtr);

        // 4. Write the Row Data at the new free space pointer
        // We use System.arraycopy because it's highly optimized natively
        System.arraycopy(recordData, 0, pageData, newFreeSpacePtr, recordData.length);

        // 5. Write the Slot (Offset and Length) at the end of the slot array
        buffer.putInt(slotArrayEnd, newFreeSpacePtr);            // Slot offset (4 bytes)
        buffer.putShort(slotArrayEnd + 4, (short) recordData.length); // Slot length (2 bytes)

        // 6. Increment the record count
        setRecordCount((short) (recordCount + 1));

        return true;
    }

    // Returns the underlying byte array so it can be written back to disk
    public byte[] getPageData() {
        return pageData;
    }
}