package com.graduate.mapper;

import com.graduate.entity.EmploymentLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface EmploymentLogMapper {

    List<EmploymentLog> selectByEmploymentId(Long employmentId);

    List<EmploymentLog> selectByGraduateId(Long graduateId);

    List<EmploymentLog> selectAll();

    int insert(EmploymentLog log);
}
