package com.graduate.mapper;

import com.graduate.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysRoleMapper {

    List<SysRole> selectAll();

    List<SysRole> selectByCondition(@Param("roleName") String roleName);

    SysRole selectById(Long id);

    SysRole selectByRoleKey(String roleKey);

    int insert(SysRole role);

    int update(SysRole role);

    int deleteById(Long id);
}
