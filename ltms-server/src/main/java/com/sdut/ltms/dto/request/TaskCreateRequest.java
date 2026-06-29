package com.sdut.ltms.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 创建运输任务请求
 */
@Data
public class TaskCreateRequest {

    @NotBlank(message = "货物名称不能为空")
    private String goodsName;

    private String goodsType;

    private BigDecimal goodsWeight;

    @NotBlank(message = "发货地址不能为空")
    private String fromAddress;

    @NotBlank(message = "收货地址不能为空")
    private String toAddress;

    @NotBlank(message = "运输公司不能为空")
    private String transportCompany;

    private LocalDateTime estimatedShipTime;
    private BigDecimal distanceKm;
    private BigDecimal baseFreight;
}
