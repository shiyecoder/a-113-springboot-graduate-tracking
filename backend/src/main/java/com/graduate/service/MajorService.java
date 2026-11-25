package com.graduate.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduate.entity.Major;
import com.graduate.mapper.MajorMapper;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

/**
 * 专业服务类
 */
@Service
public class MajorService {
    @Resource
    private MajorMapper majorMapper;

    /** 分页条件查询专业 */
    public PageInfo<Major> getByCondition(String name, Long departmentId, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Major> list = majorMapper.selectByCondition(name, departmentId);
        return new PageInfo<>(list);
    }

    /** 查询所有专业 */
    public List<Major> getAll() {
        return majorMapper.selectAll();
    }

    /** 根据ID查询专业 */
    public Major getById(Long id) {
        return majorMapper.selectById(id);
    }

    /** 根据院系ID查询专业列表 */
    public List<Major> getByDepartmentId(Long departmentId) {
        return majorMapper.selectByDepartmentId(departmentId);
    }

    /** 新增专业 */
    public int add(Major major) {
        return majorMapper.insert(major);
    }

    /** 修改专业 */
    public int update(Major major) {
        return majorMapper.update(major);
    }

    /** 删除专业 */
    public int delete(Long id) {
        return majorMapper.deleteById(id);
    }
}
