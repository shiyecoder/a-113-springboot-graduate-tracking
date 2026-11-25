package com.graduate.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 求职意向实体
 */
@Data
public class JobIntention {

    /** 主键ID */
    private Long id;

    /** 毕业生ID */
    private Long graduateId;

    /** 期望职位 */
    private String expectedJob;

    /** 期望城市 */
    private String expectedCity;

    /** 期望薪资 */
    private String expectedSalary;

    /** 期望行业 */
    private String expectedIndustry;

    /** 自我介绍 */
    private String selfIntroduction;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 毕业生姓名（非数据库字段） */
    private transient String graduateName;
}
