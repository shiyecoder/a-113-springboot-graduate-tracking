package com.graduate.mapper;

import com.graduate.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NoticeMapper {

    List<Notice> selectAll();

    List<Notice> selectByCondition(@Param("title") String title, @Param("type") String type);

    Notice selectById(Long id);

    int insert(Notice notice);

    int update(Notice notice);

    int deleteById(Long id);
}
