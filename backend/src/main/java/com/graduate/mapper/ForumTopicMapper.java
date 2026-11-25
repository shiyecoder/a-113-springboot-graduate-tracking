package com.graduate.mapper;

import com.graduate.entity.ForumTopic;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ForumTopicMapper {

    List<ForumTopic> selectAll();

    List<ForumTopic> selectByCondition(@Param("title") String title, @Param("category") String category);

    ForumTopic selectById(Long id);

    List<ForumTopic> selectByUserId(Long userId);

    int insert(ForumTopic topic);

    int update(ForumTopic topic);

    int deleteById(Long id);

    int incrementViewCount(Long id);

    int incrementCommentCount(Long id);
}
