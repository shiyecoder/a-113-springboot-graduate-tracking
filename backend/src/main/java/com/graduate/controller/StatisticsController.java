package com.graduate.controller;

import com.graduate.common.Result;
import com.graduate.service.*;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 数据统计控制器
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {
    @Resource
    private GraduateService graduateService;
    @Resource
    private EmploymentService employmentService;
    @Resource
    private CompanyService companyService;
    @Resource
    private RecruitmentService recruitmentService;
    @Resource
    private ForumTopicService forumTopicService;

    /** 获取平台概览统计数据 */
    @GetMapping("/overview")
    public Result overview() {
        Map<String, Object> data = new HashMap<>();
        // 毕业生总数
        int graduateCount = graduateService.countAll();
        data.put("graduateCount", graduateCount);
        // 已就业人数
        int employedCount = employmentService.countByStatus("就业");
        data.put("employedCount", employedCount);
        // 就业率
        double employmentRate = graduateCount > 0 ? (double) employedCount / graduateCount * 100 : 0;
        data.put("employmentRate", Math.round(employmentRate * 100.0) / 100.0);
        // 企业数量
        int companyCount = companyService.getAll().size();
        data.put("companyCount", companyCount);
        // 招聘信息数量
        int recruitmentCount = recruitmentService.getAll().size();
        data.put("recruitmentCount", recruitmentCount);
        // 论坛话题数量
        int topicCount = forumTopicService.getAll().size();
        data.put("topicCount", topicCount);
        return Result.success(data);
    }
}
