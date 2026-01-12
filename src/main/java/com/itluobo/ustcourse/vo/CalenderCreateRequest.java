package com.itluobo.ustcourse.vo;

import java.util.Set;

public class CalenderCreateRequest {
    private String calenderName;
    private Set<CalenderCourseQueryVO> courses;

    public String getCalenderName() {
        return calenderName;
    }

    public void setCalenderName(String calenderName) {
        this.calenderName = calenderName;
    }

    public Set<CalenderCourseQueryVO> getCourses() {
        return courses;
    }

    public void setCourses(Set<CalenderCourseQueryVO> courses) {
        this.courses = courses;
    }
}
