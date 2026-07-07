package com.javadb.storage;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SlottedPageTest {

    @Test
    void testEmptyPageInitialization() {
        byte[] rawData = new byte[SlottedPage.PAGE_SIZE];
        SlottedPage page = new SlottedPage(rawData);

        // A brand new page should have 0 records and free space starting at the very end
        assertEquals(0, page.getRecordCount(), "New page should have 0 records");
        assertEquals(SlottedPage.PAGE_SIZE, page.getFreeSpacePointer(), "Free space should start at 4096");
    }

    @Test
    void testInsertSingleRecord() {
        byte[] rawData = new byte[SlottedPage.PAGE_SIZE];
        SlottedPage page = new SlottedPage(rawData);

        // Create a dummy record (e.g., "Asha, 29") represented as 10 bytes
        byte[] recordData = new byte[10];

        boolean success = page.insertRecord(recordData);

        assertTrue(success, "Insert should succeed on an empty page");
        assertEquals(1, page.getRecordCount(), "Record count should be 1");

        // Free space should move UP by exactly the length of the record (10 bytes)
        assertEquals(SlottedPage.PAGE_SIZE - 10, page.getFreeSpacePointer(), "Free space pointer should move up by 10 bytes");
    }

    @Test
    void testPageFullRejection() {
        byte[] rawData = new byte[SlottedPage.PAGE_SIZE];
        SlottedPage page = new SlottedPage(rawData);

        // Try to insert a massive record that takes up almost the whole page
        // 4000 bytes of data + 6 bytes for the slot + 12 bytes for header = 4018 bytes.
        byte[] massiveRecord = new byte[4000];
        boolean success1 = page.insertRecord(massiveRecord);
        assertTrue(success1, "First massive insert should fit");

        // Try to insert another 100 byte record. 
        // We only have ~84 bytes of free space left, so this MUST fail.
        byte[] anotherRecord = new byte[100];
        boolean success2 = page.insertRecord(anotherRecord);

        assertFalse(success2, "Insert should fail and return false because the page is full");
    }
}