package com.sdut.ltms.dto.request;

import lombok.Data;

/**
 * 分配司机和车辆请求
 */
@Data
public class DriverAssignRequest {

    private Long driverId;
    private Long vehicleId;
}
