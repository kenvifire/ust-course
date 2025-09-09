package com.itluobo.ustcourse.dao;

import com.itluobo.ustcourse.domain.Calender;
import com.itluobo.ustcourse.domain.CalenderCourse;
import com.itluobo.ustcourse.mapper.CalenderCourseMapper;
import com.itluobo.ustcourse.mapper.CalenderMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CalenderDao {
    private final CalenderCourseMapper calenderCourseMapper;
    private final CalenderMapper calenderMapper;

    public CalenderDao(CalenderCourseMapper calenderCourseMapper, CalenderMapper calenderMapper) {
        this.calenderCourseMapper = calenderCourseMapper;
        this.calenderMapper = calenderMapper;
    }

    public Calender createCalender(Calender calender) {
        calenderMapper.insertCalender(calender);
        return calender;
    }
    public void addCalenderCourse(CalenderCourse calenderCourse) {
        calenderCourseMapper.addCalenderCourse(calenderCourse);
    }

    public List<CalenderCourse> getCalenderCourseList(Long calenderId) {
        return calenderCourseMapper.getCalenderCourseByCalenderId(calenderId);
    }
}
