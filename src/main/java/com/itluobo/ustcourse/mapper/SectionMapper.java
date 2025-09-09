package com.itluobo.ustcourse.mapper;

import com.itluobo.ustcourse.domain.Section;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SectionMapper {

    @Select("select id, section_name as sectionName, course_id as courseId from sections where course_id = #{courseId}")
    List<Section> getSectionByCourseId(Long courseId);

    @Select("select id, section_name as sectionName, course_id as courseId from sections where course_id = #{courseId} and section_name = #{sectionName}")
    Section getSection(Long courseId, String sectionName);

    @Insert("insert into sections(section_name, course_id ) values(#{sectionName}, #{courseId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void addSection(Section section);


    @Delete("delete from sections where course_id=#{courseId}")
    void deleteSectionByCourseId(Long courseId);
}
