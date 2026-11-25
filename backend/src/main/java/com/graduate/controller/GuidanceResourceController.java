package com.graduate.controller;

import com.graduate.common.Result;
import com.graduate.entity.GuidanceResource;
import com.graduate.service.GuidanceResourceService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

/**
 * 就业指导资源控制器
 */
@RestController
@RequestMapping("/api/guidance")
public class GuidanceResourceController {
    @Resource
    private GuidanceResourceService guidanceResourceService;

    /** 分页条件查询指导资源 */
    @GetMapping("/list")
    public Result getByCondition(@RequestParam(required = false) String title,
                                 @RequestParam(required = false) String category,
                                 @RequestParam(defaultValue = "1") int pageNum,
                                 @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(guidanceResourceService.getByCondition(title, category, pageNum, pageSize));
    }

    /** 根据ID查询指导资源（同时增加浏览次数） */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        guidanceResourceService.incrementViewCount(id);
        return Result.success(guidanceResourceService.getById(id));
    }

    /** 新增指导资源 */
    @PostMapping
    public Result add(@RequestBody GuidanceResource resource) {
        guidanceResourceService.add(resource);
        return Result.success();
    }

    /** 修改指导资源 */
    @PutMapping
    public Result update(@RequestBody GuidanceResource resource) {
        guidanceResourceService.update(resource);
        return Result.success();
    }

    /** 删除指导资源 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        guidanceResourceService.delete(id);
        return Result.success();
    }
}
