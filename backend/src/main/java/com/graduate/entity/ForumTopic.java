package com.graduate.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 论坛话题实体
 */
@Data
public class ForumTopic {

    /** 主键ID */
    private Long id;

    /** 标题 */
    private String title;

    /** 内容 */
    private String content;

    /** 分类 */
    private String category;

    /** 用户ID */
    private Long userId;

    /** 浏览次数 */
    private Integer viewCount;

    /** 评论数 */
    private Integer commentCount;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 用户名（非数据库字段） */
    private transient String userName;

    /** 用户头像（非数据库字段） */
    private transient String userAvatar;
}
