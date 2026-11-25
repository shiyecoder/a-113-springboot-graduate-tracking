package com.graduate.controller;

import com.graduate.common.Result;
import com.graduate.entity.SysRole;
import com.graduate.service.SysRoleService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 系统角色控制器
 */
@RestController
@RequestMapping("/api/role")
public class SysRoleController {
    @Resource
    private SysRoleService sysRoleService;

    /** 分页条件查询角色 */
    @GetMapping("/list")
    public Result getByCondition(@RequestParam(required = false) String roleName,
                                 @RequestParam(defaultValue = "1") int pageNum,
                                 @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(sysRoleService.getByCondition(roleName, pageNum, pageSize));
    }

    /** 查询所有角色 */
    @GetMapping("/all")
    public Result getAll() {
        return Result.success(sysRoleService.getAll());
    }

    /** 根据ID查询角色 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(sysRoleService.getById(id));
    }

    /** 新增角色 */
    @PostMapping
    public Result add(@RequestBody SysRole role) {
        sysRoleService.add(role);
        return Result.success();
    }

    /** 修改角色 */
    @PutMapping
    public Result update(@RequestBody SysRole role) {
        sysRoleService.update(role);
        return Result.success();
    }

    /** 删除角色 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        sysRoleService.delete(id);
        return Result.success();
    }

    /** 为角色分配菜单 */
    @PostMapping("/assignMenus")
    public Result assignMenus(@RequestBody Map<String, Object> params) {
        Long roleId = Long.valueOf(params.get("roleId").toString());
        List<Long> menuIds = (List<Long>) params.get("menuIds");
        sysRoleService.assignMenus(roleId, menuIds);
        return Result.success();
    }
}
