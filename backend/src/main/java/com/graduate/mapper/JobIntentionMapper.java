package com.graduate.mapper;

import com.graduate.entity.JobIntention;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface JobIntentionMapper {

    List<JobIntention> selectAll();

    List<JobIntention> selectByCondition(@Param("expectedCity") String expectedCity, @Param("expectedIndustry") String expectedIndustry, @Param("graduateId") Long graduateId);

    JobIntention selectById(Long id);

    JobIntention selectByGraduateId(Long graduateId);

    int insert(JobIntention intention);

    int update(JobIntention intention);

    int deleteById(Long id);
}
