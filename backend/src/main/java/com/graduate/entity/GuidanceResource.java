package com.graduate.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 就业指导资源实体
 */
@Data
public class GuidanceResource {

    /** 主键ID */
    private Long id;

    /** 标题 */
    private String title;

    /** 分类 */
    private String category;

    /** 内容 */
    private String content;

    /** 文件路径 */
    private String filePath;

    /** 文件名 */
    private String fileName;

    /** 浏览次数 */
    private Integer viewCount;

    /** 下载次数 */
    private Integer downloadCount;

    /** 发布者ID */
    private Long publisherId;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 发布者姓名（非数据库字段） */
    private transient String publisherName;
}
