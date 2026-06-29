package com.sdut.ltms.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 报表数据DTO
 */
public class ReportData {

    @Data
    public static class TaskSummary {
        /** 任务总数 */
        private Long totalTasks;
        /** 按公司分组统计 */
        private List<CompanyStats> byCompany;
        /** 按状态分组统计 */
        private List<StatusStats> byStatus;

        @Data
        public static class CompanyStats {
            private String company;
            private Long count;
            private Long completed;
            private BigDecimal completionRate;
        }

        @Data
        public static class StatusStats {
            private String status;
            private Long count;
        }
    }

    @Data
    public static class DriverPerformance {
        private List<DriverStats> drivers;

        @Data
        public static class DriverStats {
            private Long driverId;
            private String driverName;
            private Long totalTasks;
            private Long completedTasks;
            private BigDecimal onTimeRate;
            private BigDecimal totalDistance;
        }
    }

    @Data
    public static class CostSummary {
        private BigDecimal totalRevenue;
        private BigDecimal totalSettled;
        private BigDecimal totalUnsettled;
        private List<MonthlyCost> monthlyCosts;

        @Data
        public static class MonthlyCost {
            private String month;
            private BigDecimal amount;
            private Long taskCount;
        }
    }
}
