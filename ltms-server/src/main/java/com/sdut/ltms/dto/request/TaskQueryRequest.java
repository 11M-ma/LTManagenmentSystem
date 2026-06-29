package com.sdut.ltms.dto.request;

import lombok.Data;

/**
 * 运输任务查询请求
 */
@Data
public class TaskQueryRequest {

    private Integer page = 1;
    private Integer size = 10;
    private String status;
    private String goodsName;
    private String transportCompany;
    private String keyword; // 模糊搜索关键词
}
