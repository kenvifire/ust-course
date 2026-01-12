package com.itluobo.ustcourse.vo;

import java.util.List;

public class CalenderViewResp {
    private String calenderId;
    private String calenderName;
    private List<CalenderCourseQueryVO> courses;

    public String getCalenderId() {
        return calenderId;
    }

    public void setCalenderId(String calenderId) {
        this.calenderId = calenderId;
    }

    public String getCalenderName() {
        return calenderName;
    }

    public void setCalenderName(String calenderName) {
        this.calenderName = calenderName;
    }

    public List<CalenderCourseQueryVO> getCourses() {
        return courses;
    }

    public void setCourses(List<CalenderCourseQueryVO> courses) {
        this.courses = courses;
    }
}
