package com.sdut.ltms.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sdut.ltms.dto.response.ReportData;
import com.sdut.ltms.entity.*;
import com.sdut.ltms.mapper.*;
import com.sdut.ltms.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final TransportTaskMapper taskMapper;
    private final SettlementMapper settlementMapper;
    private final DriverMapper driverMapper;
    private final UserMapper userMapper;

    @Override
    public ReportData.TaskSummary getTaskSummary(String period, Integer year, Integer month) {
        ReportData.TaskSummary summary = new ReportData.TaskSummary();

        LambdaQueryWrapper<TransportTask> wrapper = buildTimeWrapper(year, month, period);
        filterByCompany(wrapper);
        List<TransportTask> tasks = taskMapper.selectList(wrapper);

        summary.setTotalTasks((long) tasks.size());

        // 按公司分组
        Map<String, List<TransportTask>> byCompany = tasks.stream()
                .collect(Collectors.groupingBy(t -> t.getTransportCompany() != null ? t.getTransportCompany() : "未知"));

        summary.setByCompany(byCompany.entrySet().stream().map(entry -> {
            ReportData.TaskSummary.CompanyStats stats = new ReportData.TaskSummary.CompanyStats();
            stats.setCompany(entry.getKey());
            stats.setCount((long) entry.getValue().size());
            long completed = entry.getValue().stream()
                    .filter(t -> "已送达".equals(t.getStatus())).count();
            stats.setCompleted(completed);
            stats.setCompletionRate(
                    stats.getCount() > 0
                            ? BigDecimal.valueOf(completed * 100.0 / stats.getCount()).setScale(1, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO
            );
            return stats;
        }).collect(Collectors.toList()));

        // 按状态分组
        Map<String, Long> byStatus = tasks.stream()
                .collect(Collectors.groupingBy(t -> t.getStatus() != null ? t.getStatus() : "未知", Collectors.counting()));
        summary.setByStatus(byStatus.entrySet().stream().map(entry -> {
            ReportData.TaskSummary.StatusStats stats = new ReportData.TaskSummary.StatusStats();
            stats.setStatus(entry.getKey());
            stats.setCount(entry.getValue());
            return stats;
        }).collect(Collectors.toList()));

        return summary;
    }

    @Override
    public ReportData.DriverPerformance getDriverPerformance(Integer year, Integer month) {
        ReportData.DriverPerformance performance = new ReportData.DriverPerformance();

        LambdaQueryWrapper<TransportTask> wrapper = buildTimeWrapper(year, month, "month");
        List<TransportTask> tasks = taskMapper.selectList(wrapper);

        // 按司机分组
        Map<Long, List<TransportTask>> byDriver = tasks.stream()
                .filter(t -> t.getDriverId() != null)
                .collect(Collectors.groupingBy(TransportTask::getDriverId));

        // 批量查询司机姓名，避免N+1
        Map<Long, String> driverNames = driverMapper.selectBatchIds(byDriver.keySet()).stream()
                .collect(Collectors.toMap(Driver::getId, Driver::getName));

        List<ReportData.DriverPerformance.DriverStats> driverStats = new ArrayList<>();
        for (Map.Entry<Long, List<TransportTask>> entry : byDriver.entrySet()) {
            ReportData.DriverPerformance.DriverStats stats = new ReportData.DriverPerformance.DriverStats();
            stats.setDriverId(entry.getKey());
            stats.setDriverName(driverNames.getOrDefault(entry.getKey(), "未知"));

            List<TransportTask> driverTasks = entry.getValue();
            stats.setTotalTasks((long) driverTasks.size());
            stats.setCompletedTasks(driverTasks.stream().filter(t -> "已送达".equals(t.getStatus())).count());

            BigDecimal totalDistance = driverTasks.stream()
                    .filter(t -> t.getDistanceKm() != null)
                    .map(TransportTask::getDistanceKm)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.setTotalDistance(totalDistance);

            stats.setOnTimeRate(BigDecimal.valueOf(100.0)); // 简化: 默认100%准时
            driverStats.add(stats);
        }

        // 按完成数量降序排列
        driverStats.sort((a, b) -> Long.compare(b.getCompletedTasks(), a.getCompletedTasks()));
        performance.setDrivers(driverStats);
        return performance;
    }

    @Override
    public ReportData.CostSummary getCostSummary(Integer year, Integer month) {
        ReportData.CostSummary costSummary = new ReportData.CostSummary();

        LambdaQueryWrapper<Settlement> wrapper = new LambdaQueryWrapper<>();
        if (year != null && month != null) {
            LocalDate start = LocalDate.of(year, month, 1);
            LocalDate end = start.plusMonths(1);
            wrapper.between(Settlement::getCreateTime, start.atStartOfDay(), end.atStartOfDay());
        }
        List<Settlement> settlements = settlementMapper.selectList(wrapper);

        BigDecimal totalRevenue = settlements.stream()
                .map(Settlement::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        costSummary.setTotalRevenue(totalRevenue);

        BigDecimal settled = settlements.stream()
                .filter(s -> s.getSettled() == 1)
                .map(Settlement::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        costSummary.setTotalSettled(settled);

        BigDecimal unsettled = settlements.stream()
                .filter(s -> s.getSettled() == 0)
                .map(Settlement::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        costSummary.setTotalUnsettled(unsettled);

        return costSummary;
    }

    @Override
    public void exportTasks(HttpServletResponse response, String status, Integer year, Integer month) throws IOException {
        LambdaQueryWrapper<TransportTask> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(TransportTask::getStatus, status);
        }
        if (year != null && month != null) {
            LocalDate start = LocalDate.of(year, month, 1);
            LocalDate end = start.plusMonths(1);
            wrapper.between(TransportTask::getCreateTime, start.atStartOfDay(), end.atStartOfDay());
        }

        List<TransportTask> tasks = taskMapper.selectList(wrapper);
        List<TaskExportDTO> exportData = tasks.stream().map(t -> {
            TaskExportDTO dto = new TaskExportDTO();
            dto.setTaskNo(t.getTaskNo());
            dto.setGoodsName(t.getGoodsName());
            dto.setFromAddress(t.getFromAddress());
            dto.setToAddress(t.getToAddress());
            dto.setTransportCompany(t.getTransportCompany());
            dto.setGoodsWeight(t.getGoodsWeight() != null ? t.getGoodsWeight().toString() : "");
            dto.setStatus(t.getStatus());
            dto.setTotalCost(t.getTotalCost() != null ? t.getTotalCost().toString() : "");
            dto.setCreateTime(t.getCreateTime() != null ? t.getCreateTime().toString() : "");
            return dto;
        }).collect(Collectors.toList());

        setExcelResponse(response, "运输任务报表");
        EasyExcel.write(response.getOutputStream(), TaskExportDTO.class)
                .sheet("运输任务")
                .doWrite(exportData);
    }

    @Override
    public void exportSettlements(HttpServletResponse response, Integer year, Integer month) throws IOException {
        LambdaQueryWrapper<Settlement> wrapper = new LambdaQueryWrapper<>();
        if (year != null && month != null) {
            LocalDate start = LocalDate.of(year, month, 1);
            LocalDate end = start.plusMonths(1);
            wrapper.between(Settlement::getCreateTime, start.atStartOfDay(), end.atStartOfDay());
        }

        List<Settlement> settlements = settlementMapper.selectList(wrapper);
        List<SettlementExportDTO> exportData = settlements.stream().map(s -> {
            SettlementExportDTO dto = new SettlementExportDTO();
            dto.setSettlementNo(s.getSettlementNo());
            dto.setBaseFreight(s.getBaseFreight().toString());
            dto.setDistanceFee(s.getDistanceFee().toString());
            dto.setWeightFee(s.getWeightFee().toString());
            dto.setTotalAmount(s.getTotalAmount().toString());
            dto.setSettled(s.getSettled() == 1 ? "已结算" : "未结算");
            dto.setCreateTime(s.getCreateTime() != null ? s.getCreateTime().toString() : "");
            return dto;
        }).collect(Collectors.toList());

        setExcelResponse(response, "费用结算报表");
        EasyExcel.write(response.getOutputStream(), SettlementExportDTO.class)
                .sheet("费用结算")
                .doWrite(exportData);
    }

    /**
     * 公司用户只看自己公司的数据
     */
    private void filterByCompany(LambdaQueryWrapper<TransportTask> wrapper) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null) return;
            boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            if (isAdmin) return;
            Long userId = (Long) auth.getPrincipal();
            User user = userMapper.selectById(userId);
            if (user != null) {
                wrapper.eq(TransportTask::getTransportCompany, user.getRealName());
            }
        } catch (Exception e) {
            log.warn("报表公司过滤失败，返回全部数据", e);
        }
    }

    private LambdaQueryWrapper<TransportTask> buildTimeWrapper(Integer year, Integer month, String period) {
        LambdaQueryWrapper<TransportTask> wrapper = new LambdaQueryWrapper<>();
        if (year != null && month != null) {
            LocalDate start = LocalDate.of(year, month, 1);
            LocalDate end = "quarter".equals(period) ? start.plusMonths(3) : start.plusMonths(1);
            wrapper.between(TransportTask::getCreateTime, start.atStartOfDay(), end.atStartOfDay());
        }
        return wrapper;
    }

    private void setExcelResponse(HttpServletResponse response, String filename) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String encodedName = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=UTF-8''" + encodedName + ".xlsx");
    }

    // ===== EasyExcel DTO内部类 =====

    @lombok.Data
    public static class TaskExportDTO {
        @com.alibaba.excel.annotation.ExcelProperty("任务编号")
        private String taskNo;
        @com.alibaba.excel.annotation.ExcelProperty("货物名称")
        private String goodsName;
        @com.alibaba.excel.annotation.ExcelProperty("发货地址")
        private String fromAddress;
        @com.alibaba.excel.annotation.ExcelProperty("收货地址")
        private String toAddress;
        @com.alibaba.excel.annotation.ExcelProperty("运输公司")
        private String transportCompany;
        @com.alibaba.excel.annotation.ExcelProperty("货物重量(kg)")
        private String goodsWeight;
        @com.alibaba.excel.annotation.ExcelProperty("状态")
        private String status;
        @com.alibaba.excel.annotation.ExcelProperty("总费用(元)")
        private String totalCost;
        @com.alibaba.excel.annotation.ExcelProperty("创建时间")
        private String createTime;
    }

    @lombok.Data
    public static class SettlementExportDTO {
        @com.alibaba.excel.annotation.ExcelProperty("结算单号")
        private String settlementNo;
        @com.alibaba.excel.annotation.ExcelProperty("基础运费")
        private String baseFreight;
        @com.alibaba.excel.annotation.ExcelProperty("距离费用")
        private String distanceFee;
        @com.alibaba.excel.annotation.ExcelProperty("重量费用")
        private String weightFee;
        @com.alibaba.excel.annotation.ExcelProperty("总金额")
        private String totalAmount;
        @com.alibaba.excel.annotation.ExcelProperty("结算状态")
        private String settled;
        @com.alibaba.excel.annotation.ExcelProperty("创建时间")
        private String createTime;
    }
}
