package com.graduate.controller;

import com.graduate.common.Result;
import com.graduate.entity.ForumComment;
import com.graduate.service.ForumCommentService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

/**
 * 论坛评论控制器
 */
@RestController
@RequestMapping("/api/comment")
public class ForumCommentController {
    @Resource
    private ForumCommentService forumCommentService;

    /** 根据话题ID查询评论列表 */
    @GetMapping("/topic/{topicId}")
    public Result getByTopicId(@PathVariable Long topicId) {
        return Result.success(forumCommentService.getByTopicId(topicId));
    }

    /** 新增评论 */
    @PostMapping
    public Result add(@RequestBody ForumComment comment) {
        forumCommentService.add(comment);
        return Result.success();
    }

    /** 删除评论 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        forumCommentService.delete(id);
        return Result.success();
    }
}
