package com.itluobo.ustcourse.service;

import com.itluobo.ustcourse.dao.CourseDao;
import com.itluobo.ustcourse.domain.Course;
import com.itluobo.ustcourse.domain.CourseSchedule;
import com.itluobo.ustcourse.domain.Section;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UstCourseService {
    private final CourseDao courseDao;

    public UstCourseService(CourseDao courseDao) {
        this.courseDao = courseDao;
    }

    @Transactional
    public void parseCourse(String tid, String subject) {
        String url = String.format("https://w5.ab.ust.hk/wcq/cgi-bin/%s/subject/%s", tid, subject);
        List<Course> courseList = CourseParser.parseCoursesFromUrl(url);

        for (Course course : courseList) {
            deleteCourse(course.getSubject(), course.getCourseId());

            courseDao.add(course);
            for (Section section : course.getSections()) {
                section.setCourseId(course.getId());
                courseDao.add(section);
                for (CourseSchedule schedule : section.getCourseSchedule()) {
                    schedule.setSectionId(section.getId());
                    courseDao.add(schedule);
                }
            }
        }
    }

    public List<Course> queryCourses(String query) {
        List<Course> courses = courseDao.queryCourse(query);
        for (Course course : courses) {
            List<Section> sections = courseDao.getSectionByCourseId(course.getId());
            course.setSections(sections);
        }
        return courses;
    }

    public void deleteCourse(String subject, String courseId) {
        courseDao.deleteBy(courseId, subject);
    }

    public Course getCourseDetail(String courseId, String subject, String sectionName) {
        return courseDao.getCourse(courseId, subject, sectionName);
    }

}
