package com.graduate.mapper;

import com.graduate.entity.Company;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CompanyMapper {

    List<Company> selectAll();

    List<Company> selectByCondition(@Param("companyName") String companyName, @Param("industry") String industry);

    Company selectById(Long id);

    Company selectByUserId(Long userId);

    int insert(Company company);

    int update(Company company);

    int deleteById(Long id);
}
