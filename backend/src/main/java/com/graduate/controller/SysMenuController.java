package com.graduate.controller;

import com.graduate.common.Result;
import com.graduate.entity.SysMenu;
import com.graduate.service.SysMenuService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

/**
 * 系统菜单控制器
 */
@RestController
@RequestMapping("/api/menu")
public class SysMenuController {
    @Resource
    private SysMenuService sysMenuService;

    /** 获取所有菜单树 */
    @GetMapping("/tree")
    public Result getAllMenuTree() {
        return Result.success(sysMenuService.getAllMenuTree());
    }

    /** 根据角色ID获取菜单树 */
    @GetMapping("/role/{roleId}")
    public Result getMenuTreeByRoleId(@PathVariable Long roleId) {
        return Result.success(sysMenuService.getMenuTreeByRoleId(roleId));
    }

    /** 根据角色ID获取菜单ID列表 */
    @GetMapping("/roleMenuIds/{roleId}")
    public Result getMenuIdsByRoleId(@PathVariable Long roleId) {
        return Result.success(sysMenuService.getMenuIdsByRoleId(roleId));
    }

    /** 根据ID查询菜单 */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(sysMenuService.getById(id));
    }

    /** 新增菜单 */
    @PostMapping
    public Result add(@RequestBody SysMenu menu) {
        sysMenuService.add(menu);
        return Result.success();
    }

    /** 修改菜单 */
    @PutMapping
    public Result update(@RequestBody SysMenu menu) {
        sysMenuService.update(menu);
        return Result.success();
    }

    /** 删除菜单 */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        sysMenuService.delete(id);
        return Result.success();
    }
}
