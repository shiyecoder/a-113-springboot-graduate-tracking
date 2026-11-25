package com.graduate.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 专业实体
 */
@Data
public class Major {

    /** 专业ID */
    private Long id;

    /** 所属院系ID */
    private Long departmentId;

    /** 专业名称 */
    private String name;

    /** 专业编码 */
    private String code;

    /** 专业描述 */
    private String description;

    /** 状态（0-禁用 1-正常） */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 院系名称（非数据库字段） */
    private transient String departmentName;
}
