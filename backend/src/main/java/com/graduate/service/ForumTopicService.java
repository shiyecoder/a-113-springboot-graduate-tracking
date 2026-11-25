package com.graduate.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduate.entity.ForumTopic;
import com.graduate.mapper.ForumTopicMapper;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

/**
 * 论坛话题服务类
 */
@Service
public class ForumTopicService {
    @Resource
    private ForumTopicMapper forumTopicMapper;

    /** 分页条件查询话题 */
    public PageInfo<ForumTopic> getByCondition(String title, String category, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ForumTopic> list = forumTopicMapper.selectByCondition(title, category);
        return new PageInfo<>(list);
    }

    /** 查询所有话题 */
    public List<ForumTopic> getAll() {
        return forumTopicMapper.selectAll();
    }

    /** 根据ID查询话题 */
    public ForumTopic getById(Long id) {
        return forumTopicMapper.selectById(id);
    }

    /** 根据用户ID查询话题 */
    public List<ForumTopic> getByUserId(Long userId) {
        return forumTopicMapper.selectByUserId(userId);
    }

    /** 新增话题 */
    public int add(ForumTopic topic) {
        return forumTopicMapper.insert(topic);
    }

    /** 修改话题 */
    public int update(ForumTopic topic) {
        return forumTopicMapper.update(topic);
    }

    /** 删除话题 */
    public int delete(Long id) {
        return forumTopicMapper.deleteById(id);
    }

    /** 增加浏览次数 */
    public int incrementViewCount(Long id) {
        return forumTopicMapper.incrementViewCount(id);
    }

    /** 增加评论数 */
    public int incrementCommentCount(Long id) {
        return forumTopicMapper.incrementCommentCount(id);
    }
}
