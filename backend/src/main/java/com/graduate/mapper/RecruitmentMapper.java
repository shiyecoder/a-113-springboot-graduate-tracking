package com.graduate.mapper;

import com.graduate.entity.Recruitment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RecruitmentMapper {

    List<Recruitment> selectAll();

    List<Recruitment> selectByCondition(@Param("jobTitle") String jobTitle, @Param("workCity") String workCity, @Param("status") Integer status, @Param("companyId") Long companyId);

    Recruitment selectById(Long id);

    List<Recruitment> selectByCompanyId(Long companyId);

    int insert(Recruitment recruitment);

    int update(Recruitment recruitment);

    int deleteById(Long id);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
