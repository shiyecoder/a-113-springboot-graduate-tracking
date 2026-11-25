package com.graduate.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 招聘信息实体
 */
@Data
public class Recruitment {

    /** 主键ID */
    private Long id;

    /** 企业ID */
    private Long companyId;

    /** 职位名称 */
    private String jobTitle;

    /** 职位描述 */
    private String jobDescription;

    /** 薪资范围 */
    private String salaryRange;

    /** 工作城市 */
    private String workCity;

    /** 学历要求 */
    private String educationReq;

    /** 专业要求 */
    private String majorReq;

    /** 招聘人数 */
    private Integer hireCount;

    /** 截止日期 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date deadline;

    /** 状态（0-已关闭 1-招聘中） */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 企业名称（非数据库字段） */
    private transient String companyName;
}
