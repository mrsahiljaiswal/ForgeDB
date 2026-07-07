package com.javadb.storage;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PageManagerTest {

    private PageManager pageManager;
    private final String testFilePath = "test_database.db";

    @BeforeEach
    void setUp() throws IOException {
        // This runs before every test, creating a fresh PageManager and file
        pageManager = new PageManager(testFilePath);
    }

    @AfterEach
    void tearDown() throws IOException {
        // This runs after every test to close the file and delete it
        // so we don't leave trash on your hard drive
        pageManager.close();
        Files.deleteIfExists(Path.of(testFilePath));
    }

    @Test
    void testAllocateAndReadWrite() throws IOException {
        // 1. Allocate a new page
        int pageId = pageManager.allocatePage();
        assertEquals(0, pageId, "The first allocated page should be ID 0");

        // 2. Create some dummy data (exactly 4096 bytes)
        byte[] writeData = new byte[PageManager.PAGE_SIZE];
        writeData[0] = 99; // Arbitrary marker byte at the start
        writeData[4095] = 77; // Arbitrary marker byte at the end

        // 3. Write it to disk
        pageManager.writePage(pageId, writeData);

        // 4. Read it back from disk
        byte[] readData = pageManager.readPage(pageId);

        // 5. Verify the bytes survived the round trip to the hard drive
        assertEquals(99, readData[0], "First byte should match");
        assertEquals(77, readData[4095], "Last byte should match");
        assertEquals(PageManager.PAGE_SIZE, readData.length, "Read data should be exactly 4KB");
    }
}