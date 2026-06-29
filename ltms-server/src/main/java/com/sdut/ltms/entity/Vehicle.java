package com.sdut.ltms.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 车辆信息
 */
@Data
@TableName("vehicle")
public class Vehicle {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 车牌号（唯一） */
    private String plateNumber;

    /** 车型/品牌 */
    private String model;

    /** 车辆类型: 厢式货车、平板车、冷藏车等 */
    private String vehicleType;

    /** 最大载重(kg) */
    private BigDecimal maxLoadKg;

    /** 状态: 空闲 / 运输中 */
    private String status;

    /** 所属运输公司 */
    private String ownerCompany;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
