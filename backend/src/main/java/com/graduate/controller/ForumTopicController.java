package com.graduate.controller;

import com.graduate.common.Result;
import com.graduate.entity.ForumTopic;
import com.graduate.service.ForumTopicService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 论坛话题控制器
 */
@RestController
@RequestMapping("/api/forum")
public class ForumTopicController {
    @Resource
    private ForumTopicService forumTopicService;

    /** 分页条件查询话题 */
    @GetMapping("/list")
    public Result getByCondition(@RequestParam(required = false) String title,
                                 @RequestParam(required = false) String category,
                                 @RequestParam(defaultValue = "1") int pageNum,
                                 @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(forumTopicService.getByCondition(title, category, pageNum, pageSize));
    }

    /** 根据ID查询话题（同时增加浏览次数） */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        forumTopicService.incrementViewCount(id);
        return Result.success(forumTopicService.getById(id));
    }

    /** 查询当前用户的话题 */
    @GetMapping("/mine")
    public Result getByUserId(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(forumTopicService.getByUserId(userId));
    }

    /** 新增话题 */
    @PostMapping
    public Result add(@RequestBody ForumTopic topic) {
        forumTopicService.add(topic);
        return Result.success();
    }

    /** 修改话题 */
    @PutMapping
    public Result update(@RequestBody ForumTopic topic) {
        forumTopicService.update(topic);
        return Result.success();
    }

    /** 删除话题 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        forumTopicService.delete(id);
        return Result.success();
    }
}
