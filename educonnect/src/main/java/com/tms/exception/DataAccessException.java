package com.tms.exception;

public final class DataAccessException extends TmsException {
    public DataAccessException(String operation, Throwable cause) {
        super("database operation failed: " + operation, cause);
    }
}
