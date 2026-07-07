package com.javadb.storage;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.concurrent.atomic.AtomicInteger;

public class PageManager {

    // The fundamental rule of our database: everything is a 4KB block.
    public static final int PAGE_SIZE = 4096;

    private final FileChannel fileChannel;
    private final AtomicInteger nextPageId;

    public PageManager(String filePath) throws IOException {
        // Open a file for reading and writing.
        // "rw" means it creates the file if it doesn't exist.
        RandomAccessFile file = new RandomAccessFile(filePath, "rw");
        this.fileChannel = file.getChannel();

        // Calculate the next available page ID based on the file size.
        // If the file is 8192 bytes, we already have pages 0 and 1. Next is 2.
        int totalPages = (int) (fileChannel.size() / PAGE_SIZE);
        this.nextPageId = new AtomicInteger(totalPages);
    }

    /**
     * Allocates a new, empty page at the end of the file.
     */
    public int allocatePage() {
        return nextPageId.getAndIncrement();
    }

    /**
     * Reads exactly 4096 bytes from the disk at the given pageId.
     */
    public byte[] readPage(int pageId) throws IOException {
        long offset = (long) pageId * PAGE_SIZE;
        ByteBuffer buffer = ByteBuffer.allocate(PAGE_SIZE);

        int bytesRead = fileChannel.read(buffer, offset);

        // If we read less than a full page (or hit EOF unexpectedly), handle it.
        // For a from-scratch DB, returning an empty/zeroed array is a safe default for a new page.
        if (bytesRead < PAGE_SIZE) {
            return new byte[PAGE_SIZE];
        }

        return buffer.array();
    }

    /**
     * Writes exactly 4096 bytes to the disk at the given pageId.
     */
    public void writePage(int pageId, byte[] pageData) throws IOException {
        if (pageData.length != PAGE_SIZE) {
            throw new IllegalArgumentException("Page data must be exactly 4096 bytes.");
        }

        long offset = (long) pageId * PAGE_SIZE;
        ByteBuffer buffer = ByteBuffer.wrap(pageData);

        // FileChannel might not write everything in one go, so we loop.
        while (buffer.hasRemaining()) {
            fileChannel.write(buffer, offset + buffer.position());
        }

        // Force the OS to flush the write to the physical disk (Durability!)
        fileChannel.force(false);
    }

    public void close() throws IOException {
        fileChannel.close();
    }
}