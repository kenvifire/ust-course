package com.itluobo.ustcourse.domain;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class CourseSchedule {
    private Long id;
    private Long sectionId;
    private String startDate;
    private String endDate;
    private String startTime;
    private String endTime;
    private String daysOfWeek;
    private List<DayOfWeek> weekDays = new ArrayList<>();
    String location;
    String instructor;
    String ta;
    String remarks;

    public boolean isValid() {
        return startDate != null && endDate != null && startTime != null && endTime != null;
    }

    public String getDaysOfWeek() {
        if(weekDays != null && !weekDays.isEmpty()) {
            daysOfWeek = weekDays.stream().map(DayOfWeek::toString).collect(Collectors.joining(","));
        }
        return daysOfWeek;
    }

    public void setDaysOfWeek(String daysOfWeek) {
        this.daysOfWeek = daysOfWeek;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public List<DayOfWeek> getWeekDays() {
        if(daysOfWeek != null && !daysOfWeek.isEmpty()) {
            weekDays = Arrays.stream(daysOfWeek.split(",")).map(DayOfWeek::valueOf).collect(Collectors.toList());
        }
        return weekDays;
    }
    public void addWeekDay(DayOfWeek weekDay) { weekDays.add(weekDay); }


    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public void setInstructor(String instructor) { this.instructor = instructor; }
    public void setTa(String ta) { this.ta = ta; }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }


    public String getTa() {
        return ta;
    }

    public String getInstructor() {
        return instructor;
    }

    public void setWeekDays(List<DayOfWeek> weekDays) {
        this.weekDays = weekDays;
    }

    public Long getSectionId() {
        return sectionId;
    }

    public void setSectionId(Long sectionId) {
        this.sectionId = sectionId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return String.format("开始: %s, 结束: %s, 上课时间: %s",
                startDate, endDate, weekDays);
    }

    public String getDescription() {
        StringBuilder sb = new StringBuilder();
        if(instructor != null) {
            sb.append("Instructor: ").append(instructor);
        }
        if(ta != null) {
            sb.append("\nTA: ").append(ta);
        }
        return sb.toString();
    }
}
