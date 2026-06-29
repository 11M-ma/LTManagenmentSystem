package com.sdut.ltms.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 运输任务详情
 */
@Data
public class TaskDetailResponse {

    private Long id;
    private String taskNo;
    private String goodsName;
    private String goodsType;
    private BigDecimal goodsWeight;
    private String fromAddress;
    private String toAddress;
    private String transportCompany;
    private LocalDateTime estimatedShipTime;
    private LocalDateTime actualShipTime;
    private LocalDateTime actualArriveTime;
    private String status;
    private BigDecimal distanceKm;
    private BigDecimal baseFreight;
    private BigDecimal totalCost;

    // 分配信息
    private Long driverId;
    private String driverName;
    private Long vehicleId;
    private String plateNumber;

    // 状态变更日志
    private List<StatusLogItem> statusLogs;

    @Data
    public static class StatusLogItem {
        private String fromStatus;
        private String toStatus;
        private String operatorName;
        private String remark;
        private LocalDateTime createTime;
    }
}
