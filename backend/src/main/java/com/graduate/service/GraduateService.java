package com.graduate.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduate.entity.Graduate;
import com.graduate.mapper.GraduateMapper;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

/**
 * 毕业生信息服务类
 */
@Service
public class GraduateService {
    @Resource
    private GraduateMapper graduateMapper;

    /** 分页条件查询毕业生 */
    public PageInfo<Graduate> getByCondition(String realName, String studentNo, Long departmentId, Long majorId, Integer graduationYear, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Graduate> list = graduateMapper.selectByCondition(realName, studentNo, departmentId, majorId, graduationYear);
        return new PageInfo<>(list);
    }

    /** 查询所有毕业生 */
    public List<Graduate> getAll() {
        return graduateMapper.selectAll();
    }

    /** 根据ID查询毕业生 */
    public Graduate getById(Long id) {
        return graduateMapper.selectById(id);
    }

    /** 根据用户ID查询毕业生 */
    public Graduate getByUserId(Long userId) {
        return graduateMapper.selectByUserId(userId);
    }

    /** 新增毕业生信息 */
    public int add(Graduate graduate) {
        return graduateMapper.insert(graduate);
    }

    /** 修改毕业生信息 */
    public int update(Graduate graduate) {
        return graduateMapper.update(graduate);
    }

    /** 删除毕业生信息 */
    public int delete(Long id) {
        return graduateMapper.deleteById(id);
    }

    /** 统计毕业生总数 */
    public int countAll() {
        return graduateMapper.countAll();
    }
}
