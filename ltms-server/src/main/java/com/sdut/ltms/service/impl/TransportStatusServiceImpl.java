package com.sdut.ltms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sdut.ltms.common.BusinessException;
import com.sdut.ltms.common.enums.ResourceStatus;
import com.sdut.ltms.common.enums.TaskStatus;
import com.sdut.ltms.entity.*;
import com.sdut.ltms.mapper.*;
import com.sdut.ltms.service.TransportStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransportStatusServiceImpl implements TransportStatusService {

    private final TransportTaskMapper taskMapper;
    private final TransportStatusLogMapper statusLogMapper;
    private final DriverMapper driverMapper;
    private final VehicleMapper vehicleMapper;

    @Override
    @Transactional
    public TransportTask updateStatus(Long taskId, String newStatus, String remark, Long operatorId) {
        TransportTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException(404, "运输任务不存在");
        }

        String currentStatus = task.getStatus();

        // 状态未变化
        if (currentStatus.equals(newStatus)) {
            throw new BusinessException(1001, "状态未发生变化");
        }

        // 验证状态变更合法性
        if (!TaskStatus.canTransition(currentStatus, newStatus)) {
            throw new BusinessException(1001, "状态变更不合法，只能从" + currentStatus + "变更为下一状态");
        }

        // 更新状态
        task.setStatus(newStatus);

        // 根据状态设置时间
        if (TaskStatus.IN_TRANSIT.getDisplayName().equals(newStatus)) {
            task.setActualShipTime(LocalDateTime.now());
            // 更新司机和车辆状态为"运输中"
            updateResourceStatus(task.getDriverId(), task.getVehicleId(), ResourceStatus.IN_USE);
        } else if (TaskStatus.DELIVERED.getDisplayName().equals(newStatus)) {
            task.setActualArriveTime(LocalDateTime.now());
            // 任务完成，恢复司机和车辆状态为"空闲"
            updateResourceStatus(task.getDriverId(), task.getVehicleId(), ResourceStatus.IDLE);
        }

        taskMapper.updateById(task);

        // 记录状态变更日志
        TransportStatusLog log = new TransportStatusLog();
        log.setTaskId(taskId);
        log.setFromStatus(currentStatus);
        log.setToStatus(newStatus);
        log.setOperatorId(operatorId);
        log.setRemark(remark);
        statusLogMapper.insert(log);

        return task;
    }

    @Override
    public List<TransportStatusLog> getStatusLogs(Long taskId) {
        return statusLogMapper.selectList(
                new LambdaQueryWrapper<TransportStatusLog>()
                        .eq(TransportStatusLog::getTaskId, taskId)
                        .orderByDesc(TransportStatusLog::getCreateTime)
        );
    }

    @Override
    @Transactional
    public TransportTask assignDriver(Long taskId, Long driverId, Long vehicleId) {
        TransportTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException(404, "运输任务不存在");
        }

        task.setDriverId(driverId);
        task.setVehicleId(vehicleId);
        taskMapper.updateById(task);

        // 分配后将司机和车辆状态改为"运输中"
        if (driverId != null) {
            Driver driver = driverMapper.selectById(driverId);
            if (driver != null) {
                driver.setStatus("运输中");
                driverMapper.updateById(driver);
            }
        }
        if (vehicleId != null) {
            Vehicle vehicle = vehicleMapper.selectById(vehicleId);
            if (vehicle != null) {
                vehicle.setStatus("运输中");
                vehicleMapper.updateById(vehicle);
            }
        }

        log.info("任务{}已分配司机{}和车辆{}", taskId, driverId, vehicleId);
        return task;
    }

    /**
     * 更新司机和车辆状态
     */
    private void updateResourceStatus(Long driverId, Long vehicleId, ResourceStatus status) {
        if (driverId != null) {
            Driver driver = driverMapper.selectById(driverId);
            if (driver != null) {
                driver.setStatus(status.getDisplayName());
                driverMapper.updateById(driver);
            }
        }
        if (vehicleId != null) {
            Vehicle vehicle = vehicleMapper.selectById(vehicleId);
            if (vehicle != null) {
                vehicle.setStatus(status.getDisplayName());
                vehicleMapper.updateById(vehicle);
            }
        }
    }
}
