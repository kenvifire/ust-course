package com.itluobo.ustcourse.domain;

import java.time.DayOfWeek;
import java.time.LocalTime;

public class WeeklyClassTime {
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;

    public WeeklyClassTime(DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime) {
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public DayOfWeek getDayOfWeek() { return dayOfWeek; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }

    @Override
    public String toString() {
        return String.format("%s %s - %s",
                dayOfWeek,
                formatTime(startTime),
                formatTime(endTime));
    }


    private String formatTime(LocalTime time) {
        int hour = time.getHour();
        int minute = time.getMinute();
        String period = hour < 12 ? "am" : "pm";

        if (hour > 12) hour -= 12;
        if (hour == 0) hour = 12;

        if (minute == 0) {
            return String.format("%d%s", hour, period);
        } else {
            return String.format("%d:%02d%s", hour, minute, period);
        }
    }
}

