package com.itluobo.ustcourse.mapper;

import com.itluobo.ustcourse.domain.Course;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CourseMapper {

    @Select("Select id, course_id as courseId, course_name as courseName, subject as subject,  attributes, description  from courses where course_name like #{query} limit 20")
    List<Course> queryCourses(String query);

    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert("insert into courses(course_id, course_name, subject, attributes, description) values (#{courseId}, #{courseName}, #{subject}, #{attributes}, #{description})")
    void addCourse(Course course);


    @Select("Select id, course_id as courseId, course_name as courseName, subject as subject, attributes, description  from courses where subject= #{subject} and course_id = #{courseId} limit 1")
    Course getCourse(String subject, String courseId);


    @Delete("delete from courses where id = #{id}")
    void deleteCourse(Course course);


}
