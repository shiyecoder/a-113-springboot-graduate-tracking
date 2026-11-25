package com.graduate.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduate.entity.Notice;
import com.graduate.mapper.NoticeMapper;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

/**
 * 通知公告服务类
 */
@Service
public class NoticeService {
    @Resource
    private NoticeMapper noticeMapper;

    /** 分页条件查询通知公告 */
    public PageInfo<Notice> getByCondition(String title, String type, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Notice> list = noticeMapper.selectByCondition(title, type);
        return new PageInfo<>(list);
    }

    /** 查询所有通知公告 */
    public List<Notice> getAll() {
        return noticeMapper.selectAll();
    }

    /** 根据ID查询通知公告 */
    public Notice getById(Long id) {
        return noticeMapper.selectById(id);
    }

    /** 新增通知公告 */
    public int add(Notice notice) {
        return noticeMapper.insert(notice);
    }

    /** 修改通知公告 */
    public int update(Notice notice) {
        return noticeMapper.update(notice);
    }

    /** 删除通知公告 */
    public int delete(Long id) {
        return noticeMapper.deleteById(id);
    }
}
