package com.itluobo.ustcourse.controller;

import com.itluobo.ustcourse.domain.Course;
import com.itluobo.ustcourse.domain.Section;
import com.itluobo.ustcourse.service.UstCourseService;
import com.itluobo.ustcourse.vo.CourseResp;
import com.itluobo.ustcourse.vo.ReloadRequest;
import jakarta.websocket.server.PathParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/courses/")
@CrossOrigin(origins = {"http://localhost:3000", "https://ust-calender.itluobo.com"})
public class CourseController {

    private static final Logger log = LoggerFactory.getLogger(CourseController.class);
    private static Logger logger = LoggerFactory.getLogger(CourseController.class);
    private final UstCourseService courseService;

    public CourseController(UstCourseService courseService) {
        this.courseService = courseService;
    }

    @RequestMapping("/query")
    public List<CourseResp> queryCourse(@PathParam("query")String query) {
        logger.info("query : {}", query);
        List<Course> courses = courseService.queryCourses(query);

        List<CourseResp> courseResps = new ArrayList<>();
        for (Course course : courses) {

            for(Section section : course.getSections()) {
                CourseResp courseResp = new CourseResp();
                courseResp.setId(section.getId());
                courseResp.setCourseId(course.getCourseId());
                courseResp.setSectionId(section.getId());
                courseResp.setCourseTitle(course.getCourseName());
                courseResp.setSectionName(section.getSectionName());
                courseResp.setSubject(course.getSubject());
                courseResps.add(courseResp);
            }
        }
        logger.info("query finished:{}", courseResps.size());
        return courseResps;
    }

    @PostMapping("/reload")
    public void reload(@RequestBody  ReloadRequest reloadRequest) {
        log.info("reload request received {}", reloadRequest);
        courseService.parseCourse(reloadRequest.getTermId(), reloadRequest.getSubject());
        logger.info("reload request finished");
    }
}
