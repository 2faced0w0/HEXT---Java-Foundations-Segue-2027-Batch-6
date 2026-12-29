package com.tms.util;

public class ReportSession implements AutoCloseable {
    private final String title;

    public ReportSession(String title) {
        this.title = Guard.requireText(title, "title", Guard.MAX_TITLE_LENGTH);
        System.out.println("-- open report: " + this.title);
    }

    public void line(String text) {
        System.out.println("   " + text);
    }

    @Override
    public void close() {
        System.out.println("-- close report: " + title);
    }
}