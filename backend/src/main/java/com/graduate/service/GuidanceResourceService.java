package com.graduate.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduate.entity.GuidanceResource;
import com.graduate.mapper.GuidanceResourceMapper;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

/**
 * 就业指导资源服务类
 */
@Service
public class GuidanceResourceService {
    @Resource
    private GuidanceResourceMapper guidanceResourceMapper;

    /** 分页条件查询指导资源 */
    public PageInfo<GuidanceResource> getByCondition(String title, String category, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<GuidanceResource> list = guidanceResourceMapper.selectByCondition(title, category);
        return new PageInfo<>(list);
    }

    /** 查询所有指导资源 */
    public List<GuidanceResource> getAll() {
        return guidanceResourceMapper.selectAll();
    }

    /** 根据ID查询指导资源 */
    public GuidanceResource getById(Long id) {
        return guidanceResourceMapper.selectById(id);
    }

    /** 新增指导资源 */
    public int add(GuidanceResource resource) {
        return guidanceResourceMapper.insert(resource);
    }

    /** 修改指导资源 */
    public int update(GuidanceResource resource) {
        return guidanceResourceMapper.update(resource);
    }

    /** 删除指导资源 */
    public int delete(Long id) {
        return guidanceResourceMapper.deleteById(id);
    }

    /** 增加浏览次数 */
    public int incrementViewCount(Long id) {
        return guidanceResourceMapper.incrementViewCount(id);
    }

    /** 增加下载次数 */
    public int incrementDownloadCount(Long id) {
        return guidanceResourceMapper.incrementDownloadCount(id);
    }
}
