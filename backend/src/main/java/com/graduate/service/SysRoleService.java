package com.graduate.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduate.entity.SysRole;
import com.graduate.entity.SysRoleMenu;
import com.graduate.mapper.SysRoleMapper;
import com.graduate.mapper.SysRoleMenuMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 系统角色服务类
 */
@Service
public class SysRoleService {
    @Resource
    private SysRoleMapper sysRoleMapper;
    @Resource
    private SysRoleMenuMapper sysRoleMenuMapper;

    /** 分页查询角色 */
    public PageInfo<SysRole> getByCondition(String roleName, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysRole> list = sysRoleMapper.selectByCondition(roleName);
        return new PageInfo<>(list);
    }

    /** 查询所有角色（不分页） */
    public List<SysRole> getAll() {
        return sysRoleMapper.selectAll();
    }

    /** 根据ID查询角色 */
    public SysRole getById(Long id) {
        return sysRoleMapper.selectById(id);
    }

    /** 新增角色 */
    public int add(SysRole role) {
        return sysRoleMapper.insert(role);
    }

    /** 修改角色 */
    public int update(SysRole role) {
        return sysRoleMapper.update(role);
    }

    /** 删除角色 */
    public int delete(Long id) {
        sysRoleMenuMapper.deleteByRoleId(id);
        return sysRoleMapper.deleteById(id);
    }

    /** 为角色分配菜单 */
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        sysRoleMenuMapper.deleteByRoleId(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            List<SysRoleMenu> list = new ArrayList<>();
            for (Long menuId : menuIds) {
                SysRoleMenu rm = new SysRoleMenu();
                rm.setRoleId(roleId);
                rm.setMenuId(menuId);
                list.add(rm);
            }
            sysRoleMenuMapper.batchInsert(list);
        }
    }
}
