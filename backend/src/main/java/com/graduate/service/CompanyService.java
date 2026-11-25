package com.graduate.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduate.entity.Company;
import com.graduate.mapper.CompanyMapper;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

/**
 * 企业信息服务类
 */
@Service
public class CompanyService {
    @Resource
    private CompanyMapper companyMapper;

    /** 分页条件查询企业 */
    public PageInfo<Company> getByCondition(String companyName, String industry, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Company> list = companyMapper.selectByCondition(companyName, industry);
        return new PageInfo<>(list);
    }

    /** 查询所有企业 */
    public List<Company> getAll() {
        return companyMapper.selectAll();
    }

    /** 根据ID查询企业 */
    public Company getById(Long id) {
        return companyMapper.selectById(id);
    }

    /** 根据用户ID查询企业 */
    public Company getByUserId(Long userId) {
        return companyMapper.selectByUserId(userId);
    }

    /** 新增企业 */
    public int add(Company company) {
        return companyMapper.insert(company);
    }

    /** 修改企业信息 */
    public int update(Company company) {
        return companyMapper.update(company);
    }

    /** 删除企业 */
    public int delete(Long id) {
        return companyMapper.deleteById(id);
    }
}
