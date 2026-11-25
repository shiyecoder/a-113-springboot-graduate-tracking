package com.graduate.service;

import com.graduate.entity.SysMenu;
import com.graduate.mapper.SysMenuMapper;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 系统菜单服务类
 */
@Service
public class SysMenuService {
    @Resource
    private SysMenuMapper sysMenuMapper;

    /** 查询所有菜单（树形结构） */
    public List<SysMenu> getAllMenuTree() {
        List<SysMenu> allMenus = sysMenuMapper.selectAll();
        return buildTree(allMenus, 0L);
    }

    /** 根据角色ID获取菜单树 */
    public List<SysMenu> getMenuTreeByRoleId(Long roleId) {
        List<SysMenu> menus = sysMenuMapper.selectByRoleId(roleId);
        return buildTree(menus, 0L);
    }

    /** 根据角色ID获取菜单ID列表 */
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        List<SysMenu> menus = sysMenuMapper.selectByRoleId(roleId);
        List<Long> ids = new ArrayList<>();
        for (SysMenu menu : menus) {
            ids.add(menu.getId());
        }
        return ids;
    }

    /** 根据ID查询菜单 */
    public SysMenu getById(Long id) {
        return sysMenuMapper.selectById(id);
    }

    /** 新增菜单 */
    public int add(SysMenu menu) {
        return sysMenuMapper.insert(menu);
    }

    /** 修改菜单 */
    public int update(SysMenu menu) {
        return sysMenuMapper.update(menu);
    }

    /** 删除菜单（同时删除子菜单） */
    public int delete(Long id) {
        sysMenuMapper.deleteByParentId(id);
        return sysMenuMapper.deleteById(id);
    }

    /** 构建菜单树 */
    private List<SysMenu> buildTree(List<SysMenu> menus, Long parentId) {
        List<SysMenu> tree = new ArrayList<>();
        for (SysMenu menu : menus) {
            if (menu.getParentId() != null && menu.getParentId().equals(parentId)) {
                menu.setChildren(buildTree(menus, menu.getId()));
                tree.add(menu);
            }
        }
        return tree;
    }
}
