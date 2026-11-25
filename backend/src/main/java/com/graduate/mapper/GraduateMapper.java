package com.graduate.mapper;

import com.graduate.entity.Graduate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GraduateMapper {

    List<Graduate> selectAll();

    List<Graduate> selectByCondition(@Param("realName") String realName, @Param("studentNo") String studentNo, @Param("departmentId") Long departmentId, @Param("majorId") Long majorId, @Param("graduationYear") Integer graduationYear);

    Graduate selectById(Long id);

    Graduate selectByUserId(Long userId);

    int insert(Graduate graduate);

    int update(Graduate graduate);

    int deleteById(Long id);

    int countAll();
}
