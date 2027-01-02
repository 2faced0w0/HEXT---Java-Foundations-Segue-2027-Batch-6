package com.tms.view;

import com.tms.dao.EntityTable;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

public final class ConsoleView implements AutoCloseable {
    private final Scanner scanner = new Scanner(System.in);

    public void menu() {
        show("\n0 Exit | 1 List | 2 Find | 3 Create | 4 Update | 5 Delete"
                + " | 6 Enroll | 7 Confirm payment | 8 Access | 9 Add lesson"
                + " | 10 Complete lesson | 11 Record quiz | 12 Certificate"
                + " | 13 Analytics | 14 Parallel dashboard");
    }

    public void show(Object message) { System.out.println(message); }

    public void error(String message) { System.err.println("Request rejected: " + message); }

    public String ask(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().strip();
    }

    public int number(String label) { return Integer.parseInt(ask(label)); }

    public double decimal(String label) { return Double.parseDouble(ask(label)); }

    public EntityTable table() {
        show("Tables: STUDENTS, INSTRUCTORS, COURSES, LESSONS, BATCHES, ENROLLMENTS, QUIZ_RESULTS");
        return EntityTable.valueOf(ask("Table").toUpperCase());
    }

    public Map<String, Object> values() {
        show("Enter column=value pairs, one per line; blank line finishes. Dates yyyy-MM-dd; NULL for SQL NULL.");
        Map<String, Object> values = new LinkedHashMap<>();
        while (true) {
            String line = ask("Column=value");
            if (line.isEmpty()) return values;
            int equals = line.indexOf('=');
            if (equals <= 0) throw new IllegalArgumentException("use Column=value");
            String key = line.substring(0, equals).strip();
            String text = line.substring(equals + 1).strip();
            Object value = text.equalsIgnoreCase("NULL") ? null : text;
            if (key.endsWith("Date") || key.endsWith("On")) {
                if (value != null) value = Date.valueOf(text);
            } else if (key.endsWith("ID") || key.equals("Capacity") || key.equals("SequenceOrder")
                    || key.equals("DurationMinutes")) {
                if (value != null) value = Integer.parseInt(text);
            } else if (key.equals("Price") || key.equals("Rating") || key.equals("Score")
                    || key.equals("ProgressPercent")) {
                if (value != null) value = new BigDecimal(text);
            }
            values.put(key, value);
        }
    }

    @Override public void close() { scanner.close(); }
}
