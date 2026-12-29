package com.tms.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public record BatchSchedule(LocalDate startDate, LocalDate endDate) {

    /**
     * uuuu` displays the calendar year stored in the `LocalDate`
     * `YYYY` describes a week-based year and can surprise us around the turn of the year.
     */
    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("dd-MMM-uuuu");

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
        /**
         * For a running batch, we now count from `today` through the end date.
         * Adding one includes today, so the last scheduled day reports one day remaining.
         * The earlier before-start and after-end messages still use their existing branches
         */
        long remaining = ChronoUnit.DAYS.between(today, endDate) + 1;
        return "running, " + remaining + " day(s) remaining including today";
    }

    @Override
    public String toString() {
        return DISPLAY.format(startDate) + " to " + DISPLAY.format(endDate);
    }
}
