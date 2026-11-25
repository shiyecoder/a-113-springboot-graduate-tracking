package com.graduate.controller;

import com.graduate.common.Result;
import com.graduate.entity.Graduate;
import com.graduate.service.GraduateService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 毕业生信息控制器
 */
@RestController
@RequestMapping("/api/graduate")
public class GraduateController {
    @Resource
    private GraduateService graduateService;

    /** 分页条件查询毕业生 */
    @GetMapping("/list")
    public Result getByCondition(@RequestParam(required = false) String realName,
                                 @RequestParam(required = false) String studentNo,
                                 @RequestParam(required = false) Long departmentId,
                                 @RequestParam(required = false) Long majorId,
                                 @RequestParam(required = false) Integer graduationYear,
                                 @RequestParam(defaultValue = "1") int pageNum,
                                 @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(graduateService.getByCondition(realName, studentNo, departmentId, majorId, graduationYear, pageNum, pageSize));
    }

    /** 查询当前用户的毕业生信息 */
    @GetMapping("/mine")
    public Result getByUserId(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(graduateService.getByUserId(userId));
    }

    /** 根据ID查询毕业生 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(graduateService.getById(id));
    }

    /** 新增毕业生信息 */
    @PostMapping
    public Result add(@RequestBody Graduate graduate) {
        graduateService.add(graduate);
        return Result.success();
    }

    /** 修改毕业生信息 */
    @PutMapping
    public Result update(@RequestBody Graduate graduate) {
        graduateService.update(graduate);
        return Result.success();
    }

    /** 删除毕业生信息 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        graduateService.delete(id);
        return Result.success();
    }
}
