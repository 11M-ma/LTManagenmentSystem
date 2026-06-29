package com.sdut.ltms.common.enums;

import lombok.Getter;

/**
 * 车辆/司机可用状态
 */
@Getter
public enum ResourceStatus {

    IDLE("空闲"),
    IN_USE("运输中");

    private final String displayName;

    ResourceStatus(String displayName) {
        this.displayName = displayName;
    }
}
