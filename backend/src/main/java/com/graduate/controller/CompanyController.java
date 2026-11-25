package com.graduate.controller;

import com.graduate.common.Result;
import com.graduate.entity.Company;
import com.graduate.service.CompanyService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 企业信息控制器
 */
@RestController
@RequestMapping("/api/company")
public class CompanyController {
    @Resource
    private CompanyService companyService;

    /** 分页条件查询企业 */
    @GetMapping("/list")
    public Result getByCondition(@RequestParam(required = false) String companyName,
                                 @RequestParam(required = false) String industry,
                                 @RequestParam(defaultValue = "1") int pageNum,
                                 @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(companyService.getByCondition(companyName, industry, pageNum, pageSize));
    }

    /** 查询当前用户的企业信息 */
    @GetMapping("/mine")
    public Result getByUserId(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(companyService.getByUserId(userId));
    }

    /** 根据ID查询企业 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(companyService.getById(id));
    }

    /** 新增企业 */
    @PostMapping
    public Result add(@RequestBody Company company) {
        companyService.add(company);
        return Result.success();
    }

    /** 修改企业信息 */
    @PutMapping
    public Result update(@RequestBody Company company) {
        companyService.update(company);
        return Result.success();
    }

    /** 删除企业 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        companyService.delete(id);
        return Result.success();
    }
}
