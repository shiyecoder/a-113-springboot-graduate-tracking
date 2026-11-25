package com.graduate.service;

import com.graduate.entity.EmploymentLog;
import com.graduate.mapper.EmploymentLogMapper;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

/**
 * 就业变更日志服务类
 */
@Service
public class EmploymentLogService {
    @Resource
    private EmploymentLogMapper employmentLogMapper;

    /** 查询所有变更日志 */
    public List<EmploymentLog> getAll() {
        return employmentLogMapper.selectAll();
    }

    /** 根据就业信息ID查询变更日志 */
    public List<EmploymentLog> getByEmploymentId(Long employmentId) {
        return employmentLogMapper.selectByEmploymentId(employmentId);
    }

    /** 根据毕业生ID查询变更日志 */
    public List<EmploymentLog> getByGraduateId(Long graduateId) {
        return employmentLogMapper.selectByGraduateId(graduateId);
    }

    /** 新增变更日志 */
    public int add(EmploymentLog log) {
        return employmentLogMapper.insert(log);
    }
}
