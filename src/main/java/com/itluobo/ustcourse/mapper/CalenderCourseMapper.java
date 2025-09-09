package com.itluobo.ustcourse.mapper;

import com.itluobo.ustcourse.domain.CalenderCourse;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CalenderCourseMapper {

    @Insert("INSERT INTO calender_courses(calender_id, course_id, section_name, subject) value (#{calenderId}, #{courseId},#{sectionName}, #{subject})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    public void addCalenderCourse(CalenderCourse calenderCourse);


    @Select("SELECT id, calender_id as calenderId, section_name as sectionName, course_id as courseId, subject from calender_courses where calender_id = #{calenderId}")
    public List<CalenderCourse> getCalenderCourseByCalenderId(Long calenderId);

    @Delete("Delete from calender_courses where calender_id = #{calenderId}")
    public void deleteCalenderCourse(String calenderId);

}
