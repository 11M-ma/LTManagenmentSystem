package com.sdut.ltms.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 运输任务列表项
 */
@Data
public class TaskListResponse {

    private Long id;
    private String taskNo;
    private String goodsName;
    private String goodsType;
    private BigDecimal goodsWeight;
    private String fromAddress;
    private String toAddress;
    private String transportCompany;
    private LocalDateTime estimatedShipTime;
    private String status;
    private BigDecimal totalCost;
    private LocalDateTime createTime;
}
