package com.itluobo.ustcourse.dao;


import com.itluobo.ustcourse.domain.Course;
import com.itluobo.ustcourse.domain.CourseSchedule;
import com.itluobo.ustcourse.domain.Section;
import com.itluobo.ustcourse.mapper.CourseMapper;
import com.itluobo.ustcourse.mapper.ScheduleMapper;
import com.itluobo.ustcourse.mapper.SectionMapper;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;

@Repository
public class CourseDao {
    private final SectionMapper sectionMapper;
    private final ScheduleMapper scheduleMapper;
    private final CourseMapper courseMapper;

    public CourseDao(CourseMapper courseMapper, SectionMapper sectionMapper, ScheduleMapper scheduleMapper) {
        this.courseMapper= courseMapper;
        this.sectionMapper = sectionMapper;
        this.scheduleMapper = scheduleMapper;
    }

    public List<Course> queryCourse(String query) {
        return courseMapper.queryCourses("%" + query + "%");
    }

    public void add(Course course) {
        courseMapper.addCourse(course);
    }

    public void deleteBy(String courseId, String subject) {
        Course course = courseMapper.getCourse(subject, courseId);
        if(course != null) {
            List<Section> sections = sectionMapper.getSectionByCourseId(course.getId());
            if(!sections.isEmpty()) {
                for (Section section : sections) {
                    scheduleMapper.deleteScheduleBySectionId(section.getId());
                }
            }
            sectionMapper.deleteSectionByCourseId(course.getId());
            courseMapper.deleteCourse(course);
        }

    }

    public List<Section> getSectionByCourseId(Long courseId) {
        return sectionMapper.getSectionByCourseId(courseId);
    }

    public void add(Section section) {
        sectionMapper.addSection(section);
    }

    public List<CourseSchedule> getScheduleBySectionId(Long sectionId) {
        return scheduleMapper.getScheduleBySectionId(sectionId);
    }

    public void add(CourseSchedule schedule) {
        scheduleMapper.addSchedule(schedule);
    }

    public Course getCourse(String courseId, String subject, String sectionName) {
        Course course = courseMapper.getCourse(subject, courseId);
        if(course != null) {
            Section section = sectionMapper.getSection(course.getId(), sectionName);
            List<CourseSchedule> scheduleList = scheduleMapper.getScheduleBySectionId(section.getId());
            section.setCourseSchedule(scheduleList);
            course.setSections(List.of(section));
        }
        return course;
    }

}


