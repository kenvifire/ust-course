package com.itluobo.ustcourse.controller;

import com.itluobo.ustcourse.domain.Course;
import com.itluobo.ustcourse.domain.Section;
import com.itluobo.ustcourse.service.UstCourseService;
import com.itluobo.ustcourse.vo.CourseResp;
import com.itluobo.ustcourse.vo.ReloadRequest;
import jakarta.websocket.server.PathParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/courses/")
public class CourseController {
    private final UstCourseService courseService;

    public CourseController(UstCourseService courseService) {
        this.courseService = courseService;
    }

    @RequestMapping("/query")
    public List<CourseResp> queryCourse(@PathParam("query")String query) {
        List<Course> courses = courseService.queryCourses(query);

        List<CourseResp> courseResps = new ArrayList<>();
        for (Course course : courses) {

            for(Section section : course.getSections()) {
                CourseResp courseResp = new CourseResp();
                courseResp.setCourseId(course.getCourseId());
                courseResp.setSectionId(section.getId());
                courseResp.setCourseTitle(course.getCourseName());
                courseResp.setSectionName(section.getSectionName());
                courseResp.setSubject(course.getSubject());
                courseResps.add(courseResp);
            }
        }
        return courseResps;
    }

    @PostMapping("/reload")
    public void reload(@RequestBody  ReloadRequest reloadRequest) {
        courseService.parseCourse(reloadRequest.getTermId(), reloadRequest.getSubject());
    }
}
