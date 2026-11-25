package com.graduate.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 就业信息实体
 */
@Data
public class Employment {

    /** 主键ID */
    private Long id;

    /** 毕业生ID */
    private Long graduateId;

    /** 公司名称 */
    private String companyName;

    /** 职位 */
    private String jobTitle;

    /** 薪资范围 */
    private String salaryRange;

    /** 行业 */
    private String industry;

    /** 工作城市 */
    private String city;

    /** 入职日期 */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date entryDate;

    /** 就业状态 */
    private String employmentStatus;

    /** 是否专业相关 */
    private Integer isMajorRelated;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 毕业生姓名（非数据库字段） */
    private transient String graduateName;

    /** 学号（非数据库字段） */
    private transient String studentNo;
}
