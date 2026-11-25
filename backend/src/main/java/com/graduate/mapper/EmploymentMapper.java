package com.graduate.mapper;

import com.graduate.entity.Employment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface EmploymentMapper {

    List<Employment> selectAll();

    List<Employment> selectByCondition(@Param("employmentStatus") String employmentStatus, @Param("industry") String industry, @Param("graduateName") String graduateName);

    Employment selectById(Long id);

    Employment selectByGraduateId(Long graduateId);

    int insert(Employment employment);

    int update(Employment employment);

    int deleteById(Long id);

    int countByStatus(String status);

    List<Map<String, Object>> countGroupByStatus(@Param("departmentId") Long departmentId, @Param("majorId") Long majorId, @Param("graduationYear") Integer graduationYear);

    List<Map<String, Object>> countByIndustry(@Param("departmentId") Long departmentId, @Param("majorId") Long majorId, @Param("graduationYear") Integer graduationYear);

    List<Map<String, Object>> countBySalaryRange(@Param("departmentId") Long departmentId, @Param("majorId") Long majorId, @Param("graduationYear") Integer graduationYear);

    List<Map<String, Object>> countByCity(@Param("departmentId") Long departmentId, @Param("majorId") Long majorId, @Param("graduationYear") Integer graduationYear);

    List<Map<String, Object>> countByDepartment(@Param("departmentId") Long departmentId, @Param("majorId") Long majorId, @Param("graduationYear") Integer graduationYear);

    List<Map<String, Object>> countByMajorRelated(@Param("departmentId") Long departmentId, @Param("majorId") Long majorId, @Param("graduationYear") Integer graduationYear);

    List<Map<String, Object>> countByYear(@Param("departmentId") Long departmentId, @Param("majorId") Long majorId, @Param("graduationYear") Integer graduationYear);

    List<Employment> selectAllFiltered(@Param("departmentId") Long departmentId, @Param("majorId") Long majorId, @Param("graduationYear") Integer graduationYear);
}
