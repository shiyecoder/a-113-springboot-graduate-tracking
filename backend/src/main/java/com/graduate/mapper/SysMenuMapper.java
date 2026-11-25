package com.graduate.mapper;

import com.graduate.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysMenuMapper {

    List<SysMenu> selectAll();

    SysMenu selectById(Long id);

    List<SysMenu> selectByRoleId(Long roleId);

    int insert(SysMenu menu);

    int update(SysMenu menu);

    int deleteById(Long id);

    int deleteByParentId(Long parentId);
}
