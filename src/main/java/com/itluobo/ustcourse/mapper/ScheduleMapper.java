package com.itluobo.ustcourse.mapper;

import com.itluobo.ustcourse.domain.CourseSchedule;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ScheduleMapper {

    @Select("Select id, section_id as sectionId, start_date as startDate, end_date as endDate, start_time as startTime, end_time as endTime, days_of_week as daysOfWeek, location, instructor, ta from schedules where section_id = #{sectionId}")
    public List<CourseSchedule> getScheduleBySectionId(Integer sectionId);

    @Insert("Insert into schedules(section_id, start_date, end_date, days_of_week, start_time, end_time, location, instructor, ta) values(#{sectionId}, #{startDate}, #{endDate}, #{daysOfWeek}, #{startTime}, #{endTime}, #{location}, #{instructor}, #{ta})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void addSchedule(CourseSchedule schedule);


    @Delete("delete from schedules where section_id=#{sectionId}")
    void deleteScheduleBySectionId(Long sectionId);
}
