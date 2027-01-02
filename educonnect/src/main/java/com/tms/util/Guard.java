package com.tms.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Locale;

public final class Guard {

    public static final int MAX_NAME_LENGTH = 50;
    public static final int MAX_EMAIL_LENGTH = 100;
    public static final int MAX_TITLE_LENGTH = 150;

    private Guard() {}

    public static <T> T requireNonNull(T value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " must not be null");
        }
        return value;
    }

    public static int requiredPositive(int value, String field) {
        if (value <= 0) {
            throw new IllegalArgumentException(field + " must be a positive integer, got " + value);
        }
        return value;
    }

    public static double requireRange(double value, double min, double max, String field) {
        if (!(value >= min && value <= max)) {
            throw new IllegalArgumentException(field + " must be between " + min + " and " + max + ", got " + value);
        }
        return value;
    }

    public static String requireText(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        String clean = value.strip();
        if (clean.length() > maxLength) {
            throw new IllegalArgumentException(field + " must be at most " + maxLength + " characters, got " + clean.length());
        }
        return clean;
    }

    public static BigDecimal requireNonNegative(BigDecimal value, String field) {
        requireNonNull(value, field);
        if (value.signum() < 0) {
            throw new IllegalArgumentException(field + " must be zero or positive, got " + value.toPlainString());
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public static LocalDate requireNotFuture(LocalDate date, String field) {
        requireNonNull(date, field);
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(field + " must not be in the future, got " + date);
        }
        return date;
    }

    public static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        int at = email.indexOf('@');
        return at > 0 && at == email.lastIndexOf('@') && at < email.length() - 1;
    }

    public static String requireEmail(String value, String field) {
        String email = requireText(value, field, MAX_EMAIL_LENGTH).toLowerCase(Locale.ROOT);
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException(field + " must have one '@' with text on both sides, got " + email);
        }
        return email;
    }
}