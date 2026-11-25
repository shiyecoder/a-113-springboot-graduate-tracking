package com.graduate.common;

import lombok.Data;

/**
 * 分页请求参数
 */
@Data
public class PageRequest {
    /** 当前页码，默认第1页 */
    private int pageNum = 1;
    /** 每页条数，默认10条 */
    private int pageSize = 10;
}
