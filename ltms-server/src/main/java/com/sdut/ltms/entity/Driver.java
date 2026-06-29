package com.sdut.ltms.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 司机信息
 */
@Data
@TableName("driver")
public class Driver {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 司机姓名 */
    private String name;

    /** 联系电话 */
    private String phone;

    /** 驾驶证号 */
    private String licenseNo;

    /** 状态: 空闲 / 运输中 */
    private String status;

    /** 所属公司 */
    private String company;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
