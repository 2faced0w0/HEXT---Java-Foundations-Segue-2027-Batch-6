package com.tms.controller;

import com.tms.exception.DataAccessException;
import com.tms.exception.TmsException;
import com.tms.view.ConsoleView;

import java.time.format.DateTimeParseException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** The single error boundary for console requests. */
public final class GlobalExceptionHandler {
    private static final Logger LOG = Logger.getLogger(GlobalExceptionHandler.class.getName());

    public boolean handle(RuntimeException failure, ConsoleView view) {
        if (failure instanceof DataAccessException) {
            LOG.log(Level.SEVERE, "Database request failed", failure);
            view.error("database request failed; check the connection and try again");
            return true;
        }
        if (failure instanceof TmsException || failure instanceof IllegalArgumentException
                || failure instanceof DateTimeParseException) {
            view.error(failure.getMessage());
            return true;
        }
        LOG.log(Level.SEVERE, "Unexpected console failure", failure);
        view.error("unexpected failure; stopping to protect application state");
        return false;
    }
}
