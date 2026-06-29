package com.sdut.ltms.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 更新运输任务请求
 */
@Data
public class TaskUpdateRequest {

    @NotBlank(message = "货物名称不能为空")
    private String goodsName;

    private String goodsType;

    private BigDecimal goodsWeight;
    private String fromAddress;
    private String toAddress;
    private String transportCompany;
    private LocalDateTime estimatedShipTime;
    private BigDecimal distanceKm;
    private BigDecimal baseFreight;
}
