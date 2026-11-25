package com.graduate.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduate.entity.Employment;
import com.graduate.entity.EmploymentLog;
import com.graduate.mapper.EmploymentMapper;
import com.graduate.mapper.EmploymentLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 就业信息服务类
 */
@Service
public class EmploymentService {
    @Resource
    private EmploymentMapper employmentMapper;
    @Resource
    private EmploymentLogMapper employmentLogMapper;

    /** 分页条件查询就业信息 */
    public PageInfo<Employment> getByCondition(String employmentStatus, String industry, String graduateName, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Employment> list = employmentMapper.selectByCondition(employmentStatus, industry, graduateName);
        return new PageInfo<>(list);
    }

    /** 查询所有就业信息 */
    public List<Employment> getAll() {
        return employmentMapper.selectAll();
    }

    /** 根据ID查询就业信息 */
    public Employment getById(Long id) {
        return employmentMapper.selectById(id);
    }

    /** 根据毕业生ID查询就业信息 */
    public Employment getByGraduateId(Long graduateId) {
        return employmentMapper.selectByGraduateId(graduateId);
    }

    /** 新增就业信息 */
    public int add(Employment employment) {
        return employmentMapper.insert(employment);
    }

    /** 修改就业信息（记录变更日志） */
    @Transactional
    public int update(Employment employment) {
        Employment oldEmp = employmentMapper.selectById(employment.getId());
        if (oldEmp != null) {
            recordChangeLog(oldEmp, employment);
        }
        return employmentMapper.update(employment);
    }

    /** 删除就业信息 */
    public int delete(Long id) {
        return employmentMapper.deleteById(id);
    }

    /** 按就业状态统计数量 */
    public int countByStatus(String status) {
        return employmentMapper.countByStatus(status);
    }

    /** 按就业状态分组统计 */
    public List<Map<String, Object>> countGroupByStatus(Long departmentId, Long majorId, Integer graduationYear) {
        return employmentMapper.countGroupByStatus(departmentId, majorId, graduationYear);
    }

    /** 按行业统计就业分布 */
    public List<Map<String, Object>> countByIndustry(Long departmentId, Long majorId, Integer graduationYear) {
        return employmentMapper.countByIndustry(departmentId, majorId, graduationYear);
    }

    /** 按薪资范围统计就业分布 */
    public List<Map<String, Object>> countBySalaryRange(Long departmentId, Long majorId, Integer graduationYear) {
        return employmentMapper.countBySalaryRange(departmentId, majorId, graduationYear);
    }

    /** 按城市统计就业分布 */
    public List<Map<String, Object>> countByCity(Long departmentId, Long majorId, Integer graduationYear) {
        return employmentMapper.countByCity(departmentId, majorId, graduationYear);
    }

    /** 按院系统计就业分布 */
    public List<Map<String, Object>> countByDepartment(Long departmentId, Long majorId, Integer graduationYear) {
        return employmentMapper.countByDepartment(departmentId, majorId, graduationYear);
    }

    /** 按专业相关性统计 */
    public List<Map<String, Object>> countByMajorRelated(Long departmentId, Long majorId, Integer graduationYear) {
        return employmentMapper.countByMajorRelated(departmentId, majorId, graduationYear);
    }

    /** 按年份统计就业情况 */
    public List<Map<String, Object>> countByYear(Long departmentId, Long majorId, Integer graduationYear) {
        return employmentMapper.countByYear(departmentId, majorId, graduationYear);
    }

    /** 按筛选条件查询所有就业信息（用于导出） */
    public List<Employment> getAllFiltered(Long departmentId, Long majorId, Integer graduationYear) {
        return employmentMapper.selectAllFiltered(departmentId, majorId, graduationYear);
    }

    /** 记录就业信息变更日志 */
    private void recordChangeLog(Employment oldEmp, Employment newEmp) {
        Date now = new Date();
        if (!Objects.equals(oldEmp.getCompanyName(), newEmp.getCompanyName())) {
            saveLog(oldEmp.getId(), oldEmp.getGraduateId(), "公司名称", oldEmp.getCompanyName(), newEmp.getCompanyName(), now);
        }
        if (!Objects.equals(oldEmp.getJobTitle(), newEmp.getJobTitle())) {
            saveLog(oldEmp.getId(), oldEmp.getGraduateId(), "职位", oldEmp.getJobTitle(), newEmp.getJobTitle(), now);
        }
        if (!Objects.equals(oldEmp.getSalaryRange(), newEmp.getSalaryRange())) {
            saveLog(oldEmp.getId(), oldEmp.getGraduateId(), "薪资范围", oldEmp.getSalaryRange(), newEmp.getSalaryRange(), now);
        }
        if (!Objects.equals(oldEmp.getIndustry(), newEmp.getIndustry())) {
            saveLog(oldEmp.getId(), oldEmp.getGraduateId(), "行业", oldEmp.getIndustry(), newEmp.getIndustry(), now);
        }
        if (!Objects.equals(oldEmp.getCity(), newEmp.getCity())) {
            saveLog(oldEmp.getId(), oldEmp.getGraduateId(), "工作城市", oldEmp.getCity(), newEmp.getCity(), now);
        }
        if (!Objects.equals(oldEmp.getEmploymentStatus(), newEmp.getEmploymentStatus())) {
            saveLog(oldEmp.getId(), oldEmp.getGraduateId(), "就业状态", oldEmp.getEmploymentStatus(), newEmp.getEmploymentStatus(), now);
        }
        if (!Objects.equals(oldEmp.getIsMajorRelated(), newEmp.getIsMajorRelated())) {
            saveLog(oldEmp.getId(), oldEmp.getGraduateId(), "是否专业相关",
                    oldEmp.getIsMajorRelated() == null ? "" : oldEmp.getIsMajorRelated().toString(),
                    newEmp.getIsMajorRelated() == null ? "" : newEmp.getIsMajorRelated().toString(), now);
        }
    }

    /** 保存单条变更日志 */
    private void saveLog(Long employmentId, Long graduateId, String changeField, String oldValue, String newValue, Date changeTime) {
        EmploymentLog log = new EmploymentLog();
        log.setEmploymentId(employmentId);
        log.setGraduateId(graduateId);
        log.setChangeField(changeField);
        log.setOldValue(oldValue);
        log.setNewValue(newValue);
        log.setChangeTime(changeTime);
        employmentLogMapper.insert(log);
    }
}
