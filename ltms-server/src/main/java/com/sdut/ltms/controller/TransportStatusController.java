package com.sdut.ltms.controller;

import com.sdut.ltms.common.R;
import com.sdut.ltms.dto.request.DriverAssignRequest;
import com.sdut.ltms.dto.request.StatusUpdateRequest;
import com.sdut.ltms.entity.TransportTask;
import com.sdut.ltms.entity.TransportStatusLog;
import com.sdut.ltms.service.TransportStatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class TransportStatusController {

    private final TransportStatusService statusService;

    /**
     * 更新运输任务状态
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPANY')")
    public R<TransportTask> updateStatus(@PathVariable Long id,
                                          @Valid @RequestBody StatusUpdateRequest request) {
        Long operatorId = getCurrentUserId();
        TransportTask task = statusService.updateStatus(id, request.getStatus(), request.getRemark(), operatorId);
        return R.ok("状态更新成功", task);
    }

    /**
     * 获取任务状态变更记录
     */
    @GetMapping("/{id}/status-logs")
    public R<List<TransportStatusLog>> getStatusLogs(@PathVariable Long id) {
        List<TransportStatusLog> logs = statusService.getStatusLogs(id);
        return R.ok(logs);
    }

    /**
     * 分配司机和车辆给任务
     */
    @PutMapping("/{id}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public R<TransportTask> assignDriver(@PathVariable Long id,
                                          @RequestBody DriverAssignRequest request) {
        TransportTask task = statusService.assignDriver(id, request.getDriverId(), request.getVehicleId());
        return R.ok("分配成功", task);
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Long) auth.getPrincipal();
    }
}
