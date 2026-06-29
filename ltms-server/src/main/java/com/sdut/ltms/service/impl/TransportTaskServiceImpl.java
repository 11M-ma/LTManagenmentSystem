package com.sdut.ltms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sdut.ltms.common.BusinessException;
import com.sdut.ltms.common.enums.TaskStatus;
import com.sdut.ltms.dto.request.TaskCreateRequest;
import com.sdut.ltms.dto.request.TaskQueryRequest;
import com.sdut.ltms.dto.request.TaskUpdateRequest;
import com.sdut.ltms.dto.response.TaskDetailResponse;
import com.sdut.ltms.dto.response.TaskListResponse;
import com.sdut.ltms.entity.*;
import com.sdut.ltms.mapper.*;
import com.sdut.ltms.service.TransportTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransportTaskServiceImpl extends ServiceImpl<TransportTaskMapper, TransportTask> implements TransportTaskService {

    private final TransportTaskMapper taskMapper;
    private final TransportStatusLogMapper statusLogMapper;
    private final DriverMapper driverMapper;
    private final VehicleMapper vehicleMapper;
    private final UserMapper userMapper;

    @Override
    public Page<TaskListResponse> listTasks(TaskQueryRequest request) {
        LambdaQueryWrapper<TransportTask> wrapper = new LambdaQueryWrapper<>();

        // 公司用户只能看自己公司的任务
        String userCompany = getCurrentUserCompany();
        if (userCompany != null) {
            wrapper.eq(TransportTask::getTransportCompany, userCompany);
        }

        if (StringUtils.hasText(request.getStatus())) {
            wrapper.eq(TransportTask::getStatus, request.getStatus());
        }
        if (StringUtils.hasText(request.getGoodsName())) {
            wrapper.like(TransportTask::getGoodsName, request.getGoodsName());
        }
        if (StringUtils.hasText(request.getTransportCompany())) {
            wrapper.like(TransportTask::getTransportCompany, request.getTransportCompany());
        }
        if (StringUtils.hasText(request.getKeyword())) {
            wrapper.and(w -> w
                    .like(TransportTask::getGoodsName, request.getKeyword())
                    .or()
                    .like(TransportTask::getTaskNo, request.getKeyword())
            );
        }
        wrapper.orderByDesc(TransportTask::getCreateTime);

        Page<TransportTask> page = new Page<>(request.getPage(), request.getSize());
        Page<TransportTask> result = taskMapper.selectPage(page, wrapper);

        // 转换为响应DTO
        Page<TaskListResponse> responsePage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        responsePage.setRecords(result.getRecords().stream().map(task -> {
            TaskListResponse item = new TaskListResponse();
            BeanUtils.copyProperties(task, item);
            return item;
        }).collect(Collectors.toList()));

        return responsePage;
    }

    @Override
    public TaskDetailResponse getTaskDetail(Long id) {
        TransportTask task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(404, "运输任务不存在");
        }

        // 公司用户只能看自己公司的任务
        String userCompany = getCurrentUserCompany();
        if (userCompany != null && !userCompany.equals(task.getTransportCompany())) {
            throw new BusinessException(403, "无权查看该任务");
        }

        TaskDetailResponse detail = new TaskDetailResponse();
        BeanUtils.copyProperties(task, detail);

        // 查询司机信息
        if (task.getDriverId() != null) {
            Driver driver = driverMapper.selectById(task.getDriverId());
            if (driver != null) {
                detail.setDriverName(driver.getName());
            }
        }

        // 查询车辆信息
        if (task.getVehicleId() != null) {
            Vehicle vehicle = vehicleMapper.selectById(task.getVehicleId());
            if (vehicle != null) {
                detail.setPlateNumber(vehicle.getPlateNumber());
            }
        }

        // 查询状态变更日志
        List<TransportStatusLog> logs = statusLogMapper.selectList(
                new LambdaQueryWrapper<TransportStatusLog>()
                        .eq(TransportStatusLog::getTaskId, id)
                        .orderByDesc(TransportStatusLog::getCreateTime)
        );

        // 批量查询操作人，避免N+1
        Set<Long> operatorIds = logs.stream()
                .map(TransportStatusLog::getOperatorId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, String> operatorNames = Collections.emptyMap();
        if (!operatorIds.isEmpty()) {
            operatorNames = userMapper.selectBatchIds(operatorIds).stream()
                    .collect(Collectors.toMap(User::getId, User::getRealName));
        }
        final Map<Long, String> finalOperatorNames = operatorNames;

        detail.setStatusLogs(logs.stream().map(log -> {
            TaskDetailResponse.StatusLogItem item = new TaskDetailResponse.StatusLogItem();
            item.setFromStatus(log.getFromStatus());
            item.setToStatus(log.getToStatus());
            item.setRemark(log.getRemark());
            item.setCreateTime(log.getCreateTime());
            if (log.getOperatorId() != null) {
                item.setOperatorName(finalOperatorNames.getOrDefault(log.getOperatorId(), "—"));
            }
            return item;
        }).collect(Collectors.toList()));

        return detail;
    }

    @Override
    @Transactional
    public TransportTask createTask(TaskCreateRequest request, Long userId) {
        TransportTask task = new TransportTask();
        BeanUtils.copyProperties(request, task);

        // 生成任务编号: TK + yyyyMMdd + 4位序列
        task.setTaskNo(generateTaskNo());
        task.setStatus(TaskStatus.PENDING.getDisplayName());
        task.setCreatedBy(userId);

        taskMapper.insert(task);
        return task;
    }

    @Override
    @Transactional
    public TransportTask updateTask(Long id, TaskUpdateRequest request) {
        TransportTask task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(404, "运输任务不存在");
        }

        // 只有"待发货"状态的任务可以编辑
        if (!TaskStatus.PENDING.getDisplayName().equals(task.getStatus())) {
            throw new BusinessException(1001, "该任务已开始，无法编辑");
        }

        BeanUtils.copyProperties(request, task);
        taskMapper.updateById(task);
        return task;
    }

    @Override
    @Transactional
    public void deleteTask(Long id) {
        TransportTask task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(404, "运输任务不存在");
        }

        // 只有"待发货"状态的任务可以删除
        if (!TaskStatus.PENDING.getDisplayName().equals(task.getStatus())) {
            throw new BusinessException(1001, "该任务已开始，无法删除");
        }

        taskMapper.deleteById(id);
    }

    /**
     * 获取当前用户的公司名（仅COMPANY角色返回，管理员返回null表示不限）
     */
    private String getCurrentUserCompany() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null) return null;
            String role = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(s -> s.equals("ROLE_COMPANY"))
                .findFirst().orElse(null);
            if (role == null) return null; // 管理员，不做限制
            Long userId = (Long) auth.getPrincipal();
            User user = userMapper.selectById(userId);
            return user != null ? user.getRealName() : null;
        } catch (Exception e) {
            log.warn("获取当前用户公司失败", e);
            return null;
        }
    }

    /**
     * 生成任务编号: TK + yyyyMMdd + 5位递增序号
     */
    private String generateTaskNo() {
        String prefix = "TK" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        // 查询当天最大序号
        LambdaQueryWrapper<TransportTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(TransportTask::getTaskNo, prefix)
               .orderByDesc(TransportTask::getTaskNo)
               .last("LIMIT 1");

        TransportTask lastTask = taskMapper.selectOne(wrapper);
        int seq = 1;
        if (lastTask != null) {
            String lastNo = lastTask.getTaskNo();
            String seqStr = lastNo.substring(prefix.length());
            seq = Integer.parseInt(seqStr) + 1;
        }

        return prefix + String.format("%05d", seq);
    }
}
