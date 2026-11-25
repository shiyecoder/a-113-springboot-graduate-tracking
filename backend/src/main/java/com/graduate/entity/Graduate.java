package com.graduate.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 毕业生信息实体
 */
@Data
public class Graduate {

    /** 主键ID */
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 学号 */
    private String studentNo;

    /** 真实姓名 */
    private String realName;

    /** 性别 */
    private String gender;

    /** 院系ID */
    private Long departmentId;

    /** 专业ID */
    private Long majorId;

    /** 班级 */
    private String className;

    /** 入学年份 */
    private Integer enrollmentYear;

    /** 毕业年份 */
    private Integer graduationYear;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 籍贯 */
    private String hometown;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 院系名称（非数据库字段） */
    private transient String departmentName;

    /** 专业名称（非数据库字段） */
    private transient String majorName;
}
