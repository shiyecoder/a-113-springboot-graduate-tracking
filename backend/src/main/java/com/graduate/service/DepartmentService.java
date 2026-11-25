package com.graduate.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduate.entity.Department;
import com.graduate.mapper.DepartmentMapper;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

/**
 * 院系服务类
 */
@Service
public class DepartmentService {
    @Resource
    private DepartmentMapper departmentMapper;

    /** 分页条件查询院系 */
    public PageInfo<Department> getByCondition(String name, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Department> list = departmentMapper.selectByCondition(name);
        return new PageInfo<>(list);
    }

    /** 查询所有院系 */
    public List<Department> getAll() { return departmentMapper.selectAll(); }

    /** 根据ID查询院系 */
    public Department getById(Long id) { return departmentMapper.selectById(id); }

    /** 新增院系 */
    public int add(Department dept) { return departmentMapper.insert(dept); }

    /** 修改院系 */
    public int update(Department dept) { return departmentMapper.update(dept); }

    /** 删除院系 */
    public int delete(Long id) { return departmentMapper.deleteById(id); }
}
