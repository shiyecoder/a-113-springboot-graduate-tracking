package com.graduate.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduate.entity.Recruitment;
import com.graduate.mapper.RecruitmentMapper;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

/**
 * 招聘信息服务类
 */
@Service
public class RecruitmentService {
    @Resource
    private RecruitmentMapper recruitmentMapper;

    /** 分页条件查询招聘信息 */
    public PageInfo<Recruitment> getByCondition(String jobTitle, String workCity, Integer status, Long companyId, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Recruitment> list = recruitmentMapper.selectByCondition(jobTitle, workCity, status, companyId);
        return new PageInfo<>(list);
    }

    /** 查询所有招聘信息 */
    public List<Recruitment> getAll() {
        return recruitmentMapper.selectAll();
    }

    /** 根据ID查询招聘信息 */
    public Recruitment getById(Long id) {
        return recruitmentMapper.selectById(id);
    }

    /** 根据企业ID查询招聘信息 */
    public List<Recruitment> getByCompanyId(Long companyId) {
        return recruitmentMapper.selectByCompanyId(companyId);
    }

    /** 新增招聘信息 */
    public int add(Recruitment recruitment) {
        if (recruitment.getStatus() == null) {
            recruitment.setStatus(0); // 默认待审核
        }
        return recruitmentMapper.insert(recruitment);
    }

    /** 修改招聘信息 */
    public int update(Recruitment recruitment) {
        return recruitmentMapper.update(recruitment);
    }

    /** 删除招聘信息 */
    public int delete(Long id) {
        return recruitmentMapper.deleteById(id);
    }

    /** 审核招聘信息（更新状态） */
    public int updateStatus(Long id, Integer status) {
        return recruitmentMapper.updateStatus(id, status);
    }
}
