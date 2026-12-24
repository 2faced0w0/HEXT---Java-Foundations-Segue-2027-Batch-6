package com.tms.util;

import com.tms.model.Reportable;

public final class ReportFormatter {
    private static final String HEADER= """
    TMS SNAPSHOT
    ____________
    """;

    private ReportFormatter() {}

    public static String format(Reportable... entries) {
        StringBuilder result = new StringBuilder(HEADER);
        for (Reportable entry : entries) {
            result.append(entry.reportLine()).append(System.lineSeparator());
        }
        return result.toString();
    }
}
