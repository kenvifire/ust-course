package com.itluobo.ustcourse.domain;


import java.util.List;

public class Section {
    private Long id;
    private Long courseId;
    private String sectionName;
    private String quota;
    private String enrolled;
    private String available;
    private String waitlist;
    private List<CourseSchedule> courseSchedule;


    // getters and setters
    public String getSectionName() { return sectionName; }
    public void setSectionName(String sectionName) { this.sectionName = sectionName; }


    public String getQuota() { return quota; }
    public void setQuota(String quota) { this.quota = quota; }

    public String getEnrolled() { return enrolled; }
    public void setEnrolled(String enrolled) { this.enrolled = enrolled; }

    public String getAvailable() { return available; }
    public void setAvailable(String available) { this.available = available; }

    public String getWaitlist() { return waitlist; }
    public void setWaitlist(String waitlist) { this.waitlist = waitlist; }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public List<CourseSchedule> getCourseSchedule() { return courseSchedule; }
    public void setCourseSchedule(List<CourseSchedule> courseSchedule) { this.courseSchedule = courseSchedule; }

    @Override
    public String toString() {
        return String.format(
                "  Section: %s\n   Quota: %s, Enrolled: %s, Available: %s, Waitlist: %s\n ",
                sectionName,
                quota, enrolled, available, waitlist
        );
    }
}

