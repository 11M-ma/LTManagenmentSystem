package com.sdut.ltms.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 结算单
 */
@Data
@TableName("settlement")
public class Settlement {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 结算单号 */
    private String settlementNo;

    /** 关联任务ID */
    private Long taskId;

    /** 基础运费 */
    private BigDecimal baseFreight;

    /** 距离费用 */
    private BigDecimal distanceFee;

    /** 重量费用 */
    private BigDecimal weightFee;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 是否已结算: 0=未结算, 1=已结算 */
    private Integer settled;

    /** 结算时间 */
    private LocalDateTime settledTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
