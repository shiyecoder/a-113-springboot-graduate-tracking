package com.graduate.mapper;

import com.graduate.entity.ForumComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ForumCommentMapper {

    List<ForumComment> selectByTopicId(Long topicId);

    int insert(ForumComment comment);

    int deleteById(Long id);

    int deleteByTopicId(Long topicId);
}
