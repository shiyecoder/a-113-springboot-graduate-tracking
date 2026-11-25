package com.graduate.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 论坛评论实体
 */
@Data
public class ForumComment {

    /** 主键ID */
    private Long id;

    /** 话题ID */
    private Long topicId;

    /** 用户ID */
    private Long userId;

    /** 评论内容 */
    private String content;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 用户名（非数据库字段） */
    private transient String userName;

    /** 用户头像（非数据库字段） */
    private transient String userAvatar;
}
