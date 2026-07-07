package com.javadb.wal;

import java.nio.ByteBuffer;
import java.util.zip.CRC32;

public class WalRecord {

    // Operation Types
    public static final byte OP_INSERT = 1;
    public static final byte OP_DELETE = 2;

    private final long sequenceNumber;
    private final byte opType;
    private final byte[] key;
    private final byte[] value;
    private final int checksum;

    /**
     * Constructor used when the database is WRITING a new operation to the log.
     * The checksum is calculated automatically based on the raw data.
     */
    public WalRecord(long sequenceNumber, byte opType, byte[] key, byte[] value) {
        this.sequenceNumber = sequenceNumber;
        this.opType = opType;
        this.key = key;
        this.value = value;
        this.checksum = calculateChecksum(sequenceNumber, opType, key, value);
    }

    /**
     * Constructor used when the database is READING/REPLAYING the log on startup.
     * The checksum is read straight from the disk.
     */
    public WalRecord(long sequenceNumber, byte opType, byte[] key, byte[] value, int diskChecksum) {
        this.sequenceNumber = sequenceNumber;
        this.opType = opType;
        this.key = key;
        this.value = value;
        this.checksum = diskChecksum;
    }

    /**
     * Packs the record into a raw byte array to be appended to the log file.
     */
    public byte[] serialize() {
        // Calculate total size:
        // 8 (seq) + 1 (op) + 4 (key length) + key bytes + 4 (value length) + value bytes + 4 (checksum)
        int totalSize = 8 + 1 + 4 + key.length + 4 + value.length + 4;
        ByteBuffer buffer = ByteBuffer.allocate(totalSize);

        buffer.putLong(sequenceNumber);
        buffer.put(opType);

        buffer.putInt(key.length);
        buffer.put(key);

        buffer.putInt(value.length);
        buffer.put(value);

        buffer.putInt(checksum);

        return buffer.array();
    }

    /**
     * The most important method in the WAL.
     * Verifies if the data was fully and safely written to disk.
     */
    public boolean isCorrupted() {
        int expectedChecksum = calculateChecksum(sequenceNumber, opType, key, value);
        return this.checksum != expectedChecksum;
    }

    /**
     * Computes a CRC32 hash of the record's contents.
     */
    private static int calculateChecksum(long seq, byte op, byte[] k, byte[] v) {
        CRC32 crc32 = new CRC32();

        // We hash everything EXCEPT the checksum itself
        ByteBuffer buffer = ByteBuffer.allocate(8 + 1 + 4 + k.length + 4 + v.length);
        buffer.putLong(seq);
        buffer.put(op);
        buffer.putInt(k.length);
        buffer.put(k);
        buffer.putInt(v.length);
        buffer.put(v);

        crc32.update(buffer.array());

        // CRC32 returns a 64-bit long, but it only uses 32 bits. Cast to int for storage.
        return (int) crc32.getValue();
    }

    // --- Getters ---
    public long getSequenceNumber() { return sequenceNumber; }
    public byte getOpType() { return opType; }
    public byte[] getKey() { return key; }
    public byte[] getValue() { return value; }
    public int getChecksum() { return checksum; }
}