package com.tms.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public record BatchSchedule(LocalDate startDate, LocalDate endDate) {
    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("dd-MMM-YYYY");

    public BatchSchedule{
        Objects.requireNonNull(startDate, "startDate is null");
        Objects.requireNonNull(endDate, "endDate is null");
        if(endDate.isBefore(startDate)){
            throw new IllegalArgumentException("endDate "+endDate+" is before startDate "+startDate);
        }
    }

    public long lengthInDays(){
        return ChronoUnit.DAYS.between(startDate, endDate) +1;
    }

    public String statusOn(LocalDate today){
        Objects.requireNonNull(today, "today must not be null");
        if(today.isBefore(startDate)){
            return "starts in "+ChronoUnit.DAYS.between(today, startDate)+" days";
        }
        if(today.isAfter(endDate)){
            return "ended "+ ChronoUnit.DAYS.between(endDate, today)+" days ago";
        }
        return "running, "+ChronoUnit.DAYS.between(startDate, endDate)+" days left";
    }

    @Override
    public String toString() {
        return DISPLAY.format(startDate) + " to " + DISPLAY.format(endDate);
    }
}
