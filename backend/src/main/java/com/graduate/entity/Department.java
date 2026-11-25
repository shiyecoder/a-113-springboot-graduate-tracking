package com.graduate.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 院系实体
 */
@Data
public class Department {

    /** 院系ID */
    private Long id;

    /** 院系名称 */
    private String name;

    /** 院系编码 */
    private String code;

    /** 院系描述 */
    private String description;

    /** 状态（0-禁用 1-正常） */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}
