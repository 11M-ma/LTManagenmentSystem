package com.sdut.ltms.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 费用配置（费率表）
 */
@Data
@TableName("cost_config")
public class CostConfig {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 距离费率(元/km) */
    private BigDecimal distanceRate;

    /** 重量费率(元/kg) */
    private BigDecimal weightRate;

    /** 生效起始日期 */
    private LocalDate effectiveFrom;

    /** 生效截止日期(NULL表示当前生效) */
    private LocalDate effectiveTo;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
