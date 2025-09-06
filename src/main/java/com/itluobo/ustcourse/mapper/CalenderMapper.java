package com.itluobo.ustcourse.mapper;


import com.itluobo.ustcourse.domain.Calender;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CalenderMapper {

    @Insert("INSERT INTO calender(calender_id, calender_name) values (#{calenderId}, #{calenderName})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    public void insertCalender(Calender calender);

    @Select("select id, calender_id as calenderId, calender_name as calenderName from calender where calender.calender_id = #{calenderId} limit 1")
    public Calender getCalenderById(String calenderId);
}
