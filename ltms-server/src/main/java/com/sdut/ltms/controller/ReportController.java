package com.sdut.ltms.controller;

import com.sdut.ltms.common.R;
import com.sdut.ltms.dto.response.ReportData;
import com.sdut.ltms.service.ReportService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    /**
     * 运输任务统计
     */
    @GetMapping("/task-summary")
    public R<ReportData.TaskSummary> getTaskSummary(
            @RequestParam(defaultValue = "month") String period,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        ReportData.TaskSummary summary = reportService.getTaskSummary(period, year, month);
        return R.ok(summary);
    }

    /**
     * 司机绩效统计
     */
    @GetMapping("/driver-performance")
    public R<ReportData.DriverPerformance> getDriverPerformance(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        ReportData.DriverPerformance performance = reportService.getDriverPerformance(year, month);
        return R.ok(performance);
    }

    /**
     * 费用汇总
     */
    @GetMapping("/cost-summary")
    public R<ReportData.CostSummary> getCostSummary(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        ReportData.CostSummary summary = reportService.getCostSummary(year, month);
        return R.ok(summary);
    }

    /**
     * 导出运输任务报表
     */
    @GetMapping("/export/tasks")
    @PreAuthorize("hasRole('ADMIN')")
    public void exportTasks(
            HttpServletResponse response,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) throws IOException {
        reportService.exportTasks(response, status, year, month);
    }

    /**
     * 导出结算报表
     */
    @GetMapping("/export/settlements")
    @PreAuthorize("hasRole('ADMIN')")
    public void exportSettlements(
            HttpServletResponse response,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) throws IOException {
        reportService.exportSettlements(response, year, month);
    }
}
