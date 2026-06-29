package com.sdut.ltms.common.enums;

import lombok.Getter;

/**
 * 运输任务状态枚举
 */
@Getter
public enum TaskStatus {

    PENDING("待发货", "任务已创建，等待发货"),
    IN_TRANSIT("运输中", "货物正在运输途中"),
    DELIVERED("已送达", "货物已送达目的地");

    private final String displayName;
    private final String description;

    TaskStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    /**
     * 获取允许的下一个状态
     */
    public static TaskStatus nextStatus(TaskStatus current) {
        return switch (current) {
            case PENDING -> IN_TRANSIT;
            case IN_TRANSIT -> DELIVERED;
            case DELIVERED -> null; // 终态，无下一状态
        };
    }

    /**
     * 根据显示名查找枚举
     */
    public static TaskStatus fromDisplayName(String displayName) {
        for (TaskStatus status : values()) {
            if (status.displayName.equals(displayName)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 判断状态变更是否合法（只能向前流转，不可逆）
     */
    public static boolean canTransition(String from, String to) {
        TaskStatus fromStatus = fromDisplayName(from);
        TaskStatus toStatus = fromDisplayName(to);
        if (fromStatus == null || toStatus == null) {
            return false;
        }
        return toStatus == nextStatus(fromStatus);
    }
}
