package com.sdut.ltms.service;

import com.sdut.ltms.dto.response.ReportData;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public interface ReportService {

    /**
     * 运输任务统计（按月份/季度，按公司分组）
     */
    ReportData.TaskSummary getTaskSummary(String period, Integer year, Integer month);

    /**
     * 司机绩效统计
     */
    ReportData.DriverPerformance getDriverPerformance(Integer year, Integer month);

    /**
     * 费用汇总
     */
    ReportData.CostSummary getCostSummary(Integer year, Integer month);

    /**
     * 导出任务报表到Excel
     */
    void exportTasks(HttpServletResponse response, String status, Integer year, Integer month) throws IOException;

    /**
     * 导出结算报表到Excel
     */
    void exportSettlements(HttpServletResponse response, Integer year, Integer month) throws IOException;
}
