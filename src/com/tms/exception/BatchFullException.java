package com.tms.exception;

public class BatchFullException extends TmsException {
    private final String batchCode;
    private final int capacity;

    public BatchFullException(String batchCode, int capacity) {
        super("batch " + batchCode + " is full (capacity " + capacity + ")");
        this.batchCode = batchCode;
        this.capacity = capacity;
    }

    public String getBatchCode() {
        return batchCode;
    }

    public int getCapacity() {
        return capacity;
    }
}