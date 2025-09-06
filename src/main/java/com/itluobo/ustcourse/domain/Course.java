package com.itluobo.ustcourse.domain;

import java.util.List;

public class Course {
    private Long id;
    private String subject;
    private String courseId;
    private String courseName;
    private String attributes;
    private String description;
    private List<Section> sections;

    // getters and setters
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getAttributes() { return attributes; }
    public void setAttributes(String attributes) { this.attributes = attributes; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<Section> getSections() { return sections; }
    public void setSections(List<Section> sections) { this.sections = sections; }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Course: ").append(courseName).append("\n");
        sb.append("Attributes: ").append(attributes).append("\n");
        sb.append("Description: ").append(description).append("\n");
        sb.append("Sections:\n");
        for (Section section : sections) {
            sb.append(section.toString()).append("\n");
        }
        return sb.toString();
    }
}
