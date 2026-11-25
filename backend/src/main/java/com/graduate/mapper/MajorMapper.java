package com.graduate.mapper;

import com.graduate.entity.Major;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MajorMapper {

    List<Major> selectAll();

    List<Major> selectByCondition(@Param("name") String name, @Param("departmentId") Long departmentId);

    Major selectById(Long id);

    List<Major> selectByDepartmentId(Long departmentId);

    int insert(Major major);

    int update(Major major);

    int deleteById(Long id);
}
