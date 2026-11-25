package com.graduate.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduate.common.Result;
import com.graduate.entity.EmploymentLog;
import com.graduate.service.EmploymentLogService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;

/**
 * 就业变更日志控制器
 */
@RestController
@RequestMapping("/api/employment-log")
public class EmploymentLogController {
    @Resource
    private EmploymentLogService employmentLogService;

    /** 分页查询所有变更日志 */
    @GetMapping("/list")
    public Result getAll(@RequestParam(defaultValue = "1") int pageNum,
                         @RequestParam(defaultValue = "10") int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<EmploymentLog> list = employmentLogService.getAll();
        return Result.success(new PageInfo<>(list));
    }

    /** 根据就业信息ID查询变更日志 */
    @GetMapping("/employment/{employmentId}")
    public Result getByEmploymentId(@PathVariable Long employmentId) {
        return Result.success(employmentLogService.getByEmploymentId(employmentId));
    }

    /** 根据毕业生ID查询变更日志 */
    @GetMapping("/graduate/{graduateId}")
    public Result getByGraduateId(@PathVariable Long graduateId) {
        return Result.success(employmentLogService.getByGraduateId(graduateId));
    }
}
