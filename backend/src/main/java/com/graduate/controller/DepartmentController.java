package com.graduate.controller;

import com.graduate.common.Result;
import com.graduate.entity.Department;
import com.graduate.service.DepartmentService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

/**
 * 院系管理控制器
 */
@RestController
@RequestMapping("/api/department")
public class DepartmentController {
    @Resource
    private DepartmentService departmentService;

    /** 分页条件查询院系 */
    @GetMapping("/list")
    public Result getByCondition(@RequestParam(required = false) String name,
                                 @RequestParam(defaultValue = "1") int pageNum,
                                 @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(departmentService.getByCondition(name, pageNum, pageSize));
    }

    /** 查询所有院系 */
    @GetMapping("/all")
    public Result getAll() {
        return Result.success(departmentService.getAll());
    }

    /** 根据ID查询院系 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(departmentService.getById(id));
    }

    /** 新增院系 */
    @PostMapping
    public Result add(@RequestBody Department department) {
        departmentService.add(department);
        return Result.success();
    }

    /** 修改院系 */
    @PutMapping
    public Result update(@RequestBody Department department) {
        departmentService.update(department);
        return Result.success();
    }

    /** 删除院系 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        departmentService.delete(id);
        return Result.success();
    }
}
