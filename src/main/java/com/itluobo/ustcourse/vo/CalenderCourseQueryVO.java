package com.itluobo.ustcourse.vo;

public class CalenderCourseQueryVO {
    private String courseId;
    private String subject;
    private String sectionName;

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getSectionName() {
        return sectionName;
    }

    public void setSectionName(String sectionName) {
        this.sectionName = sectionName;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof CalenderCourseQueryVO that) {
            return that.getCourseId().equals(this.getCourseId()) && that.getSubject().equals(this.getSubject()) && that.getSectionName().equals(this.getSectionName());
        }
        return false;
    }

    @Override
    public int hashCode() {
        return this.getCourseId().hashCode() + this.getSubject().hashCode() + this.getSectionName().hashCode();
    }
}
