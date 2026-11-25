package com.graduate.controller;

import com.graduate.common.Result;
import com.graduate.entity.SysUser;
import com.graduate.service.SysUserService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.Map;

/**
 * 认证控制器 - 登录注册
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Resource
    private SysUserService sysUserService;

    /** 用户登录 */
    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        if (username == null || password == null) {
            return Result.error("用户名和密码不能为空");
        }
        Map<String, Object> result = sysUserService.login(username, password);
        if (result == null) {
            return Result.error("用户名或密码错误");
        }
        if (result.containsKey("error")) {
            return Result.error(result.get("error").toString());
        }
        return Result.success("登录成功", result);
    }

    /** 用户注册 */
    @PostMapping("/register")
    public Result register(@RequestBody SysUser user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error("用户名和密码不能为空");
        }
        int result = sysUserService.register(user);
        if (result == -1) {
            return Result.error("用户名已存在");
        }
        return Result.success("注册成功，请等待审核");
    }
}
