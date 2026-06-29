package com.sdut.ltms.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sdut.ltms.common.R;
import com.sdut.ltms.dto.request.TaskCreateRequest;
import com.sdut.ltms.dto.request.TaskQueryRequest;
import com.sdut.ltms.dto.request.TaskUpdateRequest;
import com.sdut.ltms.dto.response.TaskDetailResponse;
import com.sdut.ltms.dto.response.TaskListResponse;
import com.sdut.ltms.entity.TransportTask;
import com.sdut.ltms.service.TransportTaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class TransportTaskController {

    private final TransportTaskService taskService;

    /**
     * 获取运输任务列表（分页）
     */
    @GetMapping
    public R<Page<TaskListResponse>> listTasks(TaskQueryRequest request) {
        Page<TaskListResponse> page = taskService.listTasks(request);
        return R.ok(page);
    }

    /**
     * 获取运输任务详情
     */
    @GetMapping("/{id}")
    public R<TaskDetailResponse> getTaskDetail(@PathVariable Long id) {
        TaskDetailResponse detail = taskService.getTaskDetail(id);
        return R.ok(detail);
    }

    /**
     * 创建运输任务
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public R<TransportTask> createTask(@Valid @RequestBody TaskCreateRequest request) {
        Long userId = getCurrentUserId();
        TransportTask task = taskService.createTask(request, userId);
        return R.ok("任务创建成功", task);
    }

    /**
     * 编辑运输任务
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<TransportTask> updateTask(@PathVariable Long id, @Valid @RequestBody TaskUpdateRequest request) {
        TransportTask task = taskService.updateTask(id, request);
        return R.ok("任务更新成功", task);
    }

    /**
     * 删除运输任务
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<String> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return R.ok("任务删除成功", null);
    }

    /**
     * 获取当前登录用户ID
     */
    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Long) auth.getPrincipal();
    }
}
