package com.graduate.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduate.entity.JobIntention;
import com.graduate.mapper.JobIntentionMapper;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

/**
 * 求职意向服务类
 */
@Service
public class JobIntentionService {
    @Resource
    private JobIntentionMapper jobIntentionMapper;

    /** 分页条件查询求职意向 */
    public PageInfo<JobIntention> getByCondition(String expectedCity, String expectedIndustry, Long graduateId, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<JobIntention> list = jobIntentionMapper.selectByCondition(expectedCity, expectedIndustry, graduateId);
        return new PageInfo<>(list);
    }

    /** 查询所有求职意向 */
    public List<JobIntention> getAll() {
        return jobIntentionMapper.selectAll();
    }

    /** 根据ID查询求职意向 */
    public JobIntention getById(Long id) {
        return jobIntentionMapper.selectById(id);
    }

    /** 根据毕业生ID查询求职意向 */
    public JobIntention getByGraduateId(Long graduateId) {
        return jobIntentionMapper.selectByGraduateId(graduateId);
    }

    /** 新增求职意向 */
    public int add(JobIntention intention) {
        return jobIntentionMapper.insert(intention);
    }

    /** 修改求职意向 */
    public int update(JobIntention intention) {
        return jobIntentionMapper.update(intention);
    }

    /** 删除求职意向 */
    public int delete(Long id) {
        return jobIntentionMapper.deleteById(id);
    }
}
