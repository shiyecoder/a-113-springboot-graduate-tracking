package com.graduate.mapper;

import com.graduate.entity.SysRoleMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysRoleMenuMapper {

    List<SysRoleMenu> selectByRoleId(Long roleId);

    int insert(SysRoleMenu roleMenu);

    int deleteByRoleId(Long roleId);

    int batchInsert(@Param("list") List<SysRoleMenu> list);
}
