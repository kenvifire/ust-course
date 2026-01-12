package com.itluobo.ustcourse.mapper;


import com.itluobo.ustcourse.domain.Calender;
import org.apache.ibatis.annotations.*;

@Mapper
public interface CalenderMapper {

    @Insert("INSERT INTO calender(calender_id, calender_name) values (#{calenderId}, #{calenderName})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    public void insertCalender(Calender calender);

    @Select("select id, calender_id as calenderId, calender_name as calenderName from calender where calender.calender_id = #{calenderId} limit 1")
    public Calender getCalenderById(String calenderId);

    @Update("UPDATE calender SET calender_name = #{calenderName} WHERE calender_id = #{calenderId}")
    public void updateCalenderName(@Param("calenderId") String calenderId, @Param("calenderName") String calenderName);
}
