package com.graduate.controller;

import com.graduate.common.Result;
import com.graduate.entity.SysUser;
import com.graduate.service.SysUserService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 系统用户控制器
 */
@RestController
@RequestMapping("/api/user")
public class SysUserController {
    @Resource
    private SysUserService sysUserService;

    /** 分页条件查询用户 */
    @GetMapping("/list")
    public Result getByCondition(@RequestParam(required = false) String realName,
                                 @RequestParam(required = false) Long roleId,
                                 @RequestParam(required = false) Integer status,
                                 @RequestParam(defaultValue = "1") int pageNum,
                                 @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(sysUserService.getByCondition(realName, roleId, status, pageNum, pageSize));
    }

    /** 查询待审核用户 */
    @GetMapping("/audit")
    public Result getByStatus(@RequestParam(defaultValue = "1") int pageNum,
                              @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(sysUserService.getByStatus(0, pageNum, pageSize));
    }

    /** 获取当前登录用户信息 */
    @GetMapping("/info")
    public Result getCurrentUser(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(sysUserService.getById(userId));
    }

    /** 根据ID查询用户 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(sysUserService.getById(id));
    }

    /** 新增用户 */
    @PostMapping
    public Result add(@RequestBody SysUser user) {
        sysUserService.add(user);
        return Result.success();
    }

    /** 修改用户信息 */
    @PutMapping
    public Result update(@RequestBody SysUser user) {
        sysUserService.update(user);
        return Result.success();
    }

    /** 删除用户 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        sysUserService.delete(id);
        return Result.success();
    }

    /** 审核用户（更新状态） */
    @PutMapping("/status")
    public Result updateStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        sysUserService.updateStatus(id, status);
        return Result.success();
    }

    /** 修改密码 */
    @PutMapping("/password")
    public Result updatePassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        int result = sysUserService.updatePassword(userId, oldPassword, newPassword);
        if (result == -1) {
            return Result.error("原密码错误");
        }
        return Result.success("密码修改成功");
    }

    /** 更新头像 */
    @PostMapping("/avatar")
    public Result updateAvatar(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String avatar = params.get("avatar");
        sysUserService.updateAvatar(userId, avatar);
        return Result.success();
    }
}
