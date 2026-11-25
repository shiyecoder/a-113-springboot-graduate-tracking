package com.graduate.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 就业变更日志实体
 */
@Data
public class EmploymentLog {

    /** 主键ID */
    private Long id;

    /** 就业信息ID */
    private Long employmentId;

    /** 毕业生ID */
    private Long graduateId;

    /** 变更字段 */
    private String changeField;

    /** 旧值 */
    private String oldValue;

    /** 新值 */
    private String newValue;

    /** 变更时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date changeTime;
}
