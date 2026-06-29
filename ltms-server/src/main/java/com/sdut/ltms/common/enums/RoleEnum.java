package com.sdut.ltms.common.enums;

import lombok.Getter;

/**
 * 用户角色枚举
 */
@Getter
public enum RoleEnum {

    ADMIN("ROLE_ADMIN", "管理员"),
    COMPANY("ROLE_COMPANY", "运输公司");

    private final String roleName;
    private final String displayName;

    RoleEnum(String roleName, String displayName) {
        this.roleName = roleName;
        this.displayName = displayName;
    }
}
