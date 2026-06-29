package com.sdut.ltms.service;

import com.sdut.ltms.entity.TransportTask;
import com.sdut.ltms.entity.TransportStatusLog;

import java.util.List;

public interface TransportStatusService {

    /**
     * 更新运输状态
     */
    TransportTask updateStatus(Long taskId, String newStatus, String remark, Long operatorId);

    /**
     * 获取任务的状态变更记录
     */
    List<TransportStatusLog> getStatusLogs(Long taskId);

    /**
     * 分配司机和车辆给任务（含事务保护）
     */
    TransportTask assignDriver(Long taskId, Long driverId, Long vehicleId);
}
