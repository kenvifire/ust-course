package com.itluobo.ustcourse.service;

import com.itluobo.ustcourse.dao.CalenderDao;
import com.itluobo.ustcourse.domain.Calender;
import com.itluobo.ustcourse.domain.CalenderCourse;
import com.itluobo.ustcourse.mapper.CalenderCourseMapper;
import com.itluobo.ustcourse.mapper.CalenderMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class CalenderService {

    private final CalenderMapper calenderMapper;
    private final CalenderCourseMapper calenderCourseMapper;
    private CalenderDao calenderDao;

    public CalenderService(CalenderDao calenderDao, CalenderMapper calenderMapper, CalenderCourseMapper calenderCourseMapper) {
        this.calenderDao = calenderDao;
        this.calenderMapper = calenderMapper;
        this.calenderCourseMapper = calenderCourseMapper;
    }

    public Calender createCalender(Calender calender) {
        calenderDao.createCalender(calender);
        return calender;
    }

    public void addSchedule(Long calenderId, String courseId, String subject, String sectionName) {
        CalenderCourse calenderCourse = new CalenderCourse();
        calenderCourse.setCalenderId(calenderId);
        calenderCourse.setCourseId(courseId);
        calenderCourse.setSubject(subject);
        calenderCourse.setSectionName(sectionName);
        calenderDao.addCalenderCourse(calenderCourse);
    }

    public void removeSchedule(Long calenderId) {
        calenderCourseMapper.deleteCalenderCourse(calenderId);
    }
    public List<CalenderCourse> getCalenderCourseList(String calenderId) {
        Calender calender = calenderMapper.getCalenderById(calenderId);
        return calenderDao.getCalenderCourseList(calender.getId());
    }

    public Calender getCalenderById(String calenderId) {
        return calenderMapper.getCalenderById(calenderId);
    }

    public void updateCalenderName(String calenderId, String calenderName) {
        calenderMapper.updateCalenderName(calenderId, calenderName);
    }

}
