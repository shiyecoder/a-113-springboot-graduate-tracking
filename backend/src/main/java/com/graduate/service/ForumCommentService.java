package com.graduate.service;

import com.graduate.entity.ForumComment;
import com.graduate.mapper.ForumCommentMapper;
import com.graduate.mapper.ForumTopicMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.List;

/**
 * 论坛评论服务类
 */
@Service
public class ForumCommentService {
    @Resource
    private ForumCommentMapper forumCommentMapper;
    @Resource
    private ForumTopicMapper forumTopicMapper;

    /** 根据话题ID查询评论列表 */
    public List<ForumComment> getByTopicId(Long topicId) {
        return forumCommentMapper.selectByTopicId(topicId);
    }

    /** 新增评论（同时增加话题评论数） */
    @Transactional
    public int add(ForumComment comment) {
        int result = forumCommentMapper.insert(comment);
        if (result > 0) {
            forumTopicMapper.incrementCommentCount(comment.getTopicId());
        }
        return result;
    }

    /** 删除评论 */
    public int delete(Long id) {
        return forumCommentMapper.deleteById(id);
    }

    /** 根据话题ID删除所有评论 */
    public int deleteByTopicId(Long topicId) {
        return forumCommentMapper.deleteByTopicId(topicId);
    }
}
