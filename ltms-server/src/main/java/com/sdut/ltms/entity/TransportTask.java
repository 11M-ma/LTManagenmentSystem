package com.sdut.ltms.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 运输任务
 */
@Data
@TableName("transport_task")
public class TransportTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 任务编号，格式: TK+yyyyMMdd+5位序列号 */
    private String taskNo;

    /** 货物名称 */
    private String goodsName;

    /** 货物类型 */
    private String goodsType;

    /** 货物重量(kg) */
    private BigDecimal goodsWeight;

    /** 发货地址 */
    private String fromAddress;

    /** 收货地址 */
    private String toAddress;

    /** 运输公司 */
    private String transportCompany;

    /** 预计发货时间 */
    private LocalDateTime estimatedShipTime;

    /** 实际发货时间 */
    private LocalDateTime actualShipTime;

    /** 实际到达时间 */
    private LocalDateTime actualArriveTime;

    /** 任务状态: 待发货 / 运输中 / 已送达 */
    private String status;

    /** 分配的司机ID */
    private Long driverId;

    /** 分配的车辆ID */
    private Long vehicleId;

    /** 运输距离(km) */
    private BigDecimal distanceKm;

    /** 基础运费 */
    private BigDecimal baseFreight;

    /** 计算后的总费用 */
    private BigDecimal totalCost;

    /** 创建人ID */
    private Long createdBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
