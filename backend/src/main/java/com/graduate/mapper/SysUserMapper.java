package com.graduate.mapper;

import com.graduate.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysUserMapper {

    List<SysUser> selectAll();

    List<SysUser> selectByCondition(@Param("realName") String realName, @Param("roleId") Long roleId, @Param("status") Integer status);

    SysUser selectById(Long id);

    SysUser selectByUsername(String username);

    List<SysUser> selectByRoleId(Long roleId);

    List<SysUser> selectByStatus(Integer status);

    int insert(SysUser user);

    int update(SysUser user);

    int deleteById(Long id);

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    int updateAvatar(@Param("id") Long id, @Param("avatar") String avatar);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
