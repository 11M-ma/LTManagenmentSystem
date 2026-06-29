package com.sdut.ltms.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sdut.ltms.dto.request.TaskCreateRequest;
import com.sdut.ltms.dto.request.TaskQueryRequest;
import com.sdut.ltms.dto.request.TaskUpdateRequest;
import com.sdut.ltms.dto.response.TaskDetailResponse;
import com.sdut.ltms.dto.response.TaskListResponse;
import com.sdut.ltms.entity.TransportTask;

public interface TransportTaskService extends IService<TransportTask> {

    Page<TaskListResponse> listTasks(TaskQueryRequest request);

    TaskDetailResponse getTaskDetail(Long id);

    TransportTask createTask(TaskCreateRequest request, Long userId);

    TransportTask updateTask(Long id, TaskUpdateRequest request);

    void deleteTask(Long id);
}
