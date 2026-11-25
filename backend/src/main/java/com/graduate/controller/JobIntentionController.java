package com.graduate.controller;

import com.graduate.common.Result;
import com.graduate.entity.JobIntention;
import com.graduate.service.JobIntentionService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

/**
 * 求职意向控制器
 */
@RestController
@RequestMapping("/api/intention")
public class JobIntentionController {
    @Resource
    private JobIntentionService jobIntentionService;

    /** 分页条件查询求职意向 */
    @GetMapping("/list")
    public Result getByCondition(@RequestParam(required = false) String expectedCity,
                                 @RequestParam(required = false) String expectedIndustry,
                                 @RequestParam(required = false) Long graduateId,
                                 @RequestParam(defaultValue = "1") int pageNum,
                                 @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(jobIntentionService.getByCondition(expectedCity, expectedIndustry, graduateId, pageNum, pageSize));
    }

    /** 根据毕业生ID查询求职意向 */
    @GetMapping("/mine/{graduateId}")
    public Result getByGraduateId(@PathVariable Long graduateId) {
        return Result.success(jobIntentionService.getByGraduateId(graduateId));
    }

    /** 根据ID查询求职意向 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(jobIntentionService.getById(id));
    }

    /** 新增求职意向 */
    @PostMapping
    public Result add(@RequestBody JobIntention intention) {
        jobIntentionService.add(intention);
        return Result.success();
    }

    /** 修改求职意向 */
    @PutMapping
    public Result update(@RequestBody JobIntention intention) {
        jobIntentionService.update(intention);
        return Result.success();
    }

    /** 删除求职意向 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        jobIntentionService.delete(id);
        return Result.success();
    }
}
