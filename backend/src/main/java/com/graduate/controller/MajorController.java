package com.graduate.controller;

import com.graduate.common.Result;
import com.graduate.entity.Major;
import com.graduate.service.MajorService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

/**
 * 专业管理控制器
 */
@RestController
@RequestMapping("/api/major")
public class MajorController {
    @Resource
    private MajorService majorService;

    /** 分页条件查询专业 */
    @GetMapping("/list")
    public Result getByCondition(@RequestParam(required = false) String name,
                                 @RequestParam(required = false) Long departmentId,
                                 @RequestParam(defaultValue = "1") int pageNum,
                                 @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(majorService.getByCondition(name, departmentId, pageNum, pageSize));
    }

    /** 查询所有专业 */
    @GetMapping("/all")
    public Result getAll() {
        return Result.success(majorService.getAll());
    }

    /** 根据ID查询专业 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(majorService.getById(id));
    }

    /** 根据院系ID查询专业列表 */
    @GetMapping("/dept/{departmentId}")
    public Result getByDepartmentId(@PathVariable Long departmentId) {
        return Result.success(majorService.getByDepartmentId(departmentId));
    }

    /** 新增专业 */
    @PostMapping
    public Result add(@RequestBody Major major) {
        majorService.add(major);
        return Result.success();
    }

    /** 修改专业 */
    @PutMapping
    public Result update(@RequestBody Major major) {
        majorService.update(major);
        return Result.success();
    }

    /** 删除专业 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        majorService.delete(id);
        return Result.success();
    }
}
