package com.graduate.controller;

import com.graduate.common.Result;
import com.graduate.entity.Recruitment;
import com.graduate.service.RecruitmentService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.Map;

/**
 * 招聘信息控制器
 */
@RestController
@RequestMapping("/api/recruitment")
public class RecruitmentController {
    @Resource
    private RecruitmentService recruitmentService;

    /** 分页条件查询招聘信息 */
    @GetMapping("/list")
    public Result getByCondition(@RequestParam(required = false) String jobTitle,
                                 @RequestParam(required = false) String workCity,
                                 @RequestParam(required = false) Integer status,
                                 @RequestParam(required = false) Long companyId,
                                 @RequestParam(defaultValue = "1") int pageNum,
                                 @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(recruitmentService.getByCondition(jobTitle, workCity, status, companyId, pageNum, pageSize));
    }

    /** 根据ID查询招聘信息 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(recruitmentService.getById(id));
    }

    /** 根据企业ID查询招聘信息 */
    @GetMapping("/company/{companyId}")
    public Result getByCompanyId(@PathVariable Long companyId) {
        return Result.success(recruitmentService.getByCompanyId(companyId));
    }

    /** 新增招聘信息 */
    @PostMapping
    public Result add(@RequestBody Recruitment recruitment) {
        recruitmentService.add(recruitment);
        return Result.success();
    }

    /** 修改招聘信息 */
    @PutMapping
    public Result update(@RequestBody Recruitment recruitment) {
        recruitmentService.update(recruitment);
        return Result.success();
    }

    /** 删除招聘信息 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        recruitmentService.delete(id);
        return Result.success();
    }

    /** 审核招聘信息（更新状态） */
    @PutMapping("/audit")
    public Result updateStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        recruitmentService.updateStatus(id, status);
        return Result.success();
    }
}
