package com.graduate.mapper;

import com.graduate.entity.Department;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DepartmentMapper {

    List<Department> selectAll();

    List<Department> selectByCondition(@Param("name") String name);

    Department selectById(Long id);

    int insert(Department department);

    int update(Department department);

    int deleteById(Long id);
}
