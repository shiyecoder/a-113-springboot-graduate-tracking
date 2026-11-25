package com.graduate.controller;

import com.graduate.common.Result;
import com.graduate.entity.Notice;
import com.graduate.service.NoticeService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

/**
 * 通知公告控制器
 */
@RestController
@RequestMapping("/api/notice")
public class NoticeController {
    @Resource
    private NoticeService noticeService;

    /** 分页条件查询通知公告 */
    @GetMapping("/list")
    public Result getByCondition(@RequestParam(required = false) String title,
                                 @RequestParam(required = false) String type,
                                 @RequestParam(defaultValue = "1") int pageNum,
                                 @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(noticeService.getByCondition(title, type, pageNum, pageSize));
    }

    /** 根据ID查询通知公告 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(noticeService.getById(id));
    }

    /** 新增通知公告 */
    @PostMapping
    public Result add(@RequestBody Notice notice) {
        noticeService.add(notice);
        return Result.success();
    }

    /** 修改通知公告 */
    @PutMapping
    public Result update(@RequestBody Notice notice) {
        noticeService.update(notice);
        return Result.success();
    }

    /** 删除通知公告 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        noticeService.delete(id);
        return Result.success();
    }
}
