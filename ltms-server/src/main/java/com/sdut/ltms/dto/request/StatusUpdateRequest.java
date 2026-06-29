package com.sdut.ltms.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 状态更新请求
 */
@Data
public class StatusUpdateRequest {

    @NotBlank(message = "状态不能为空")
    private String status;

    private String remark;
}
