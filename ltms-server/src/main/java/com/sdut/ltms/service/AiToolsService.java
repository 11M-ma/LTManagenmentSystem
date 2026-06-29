package com.sdut.ltms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sdut.ltms.entity.*;
import com.sdut.ltms.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AI 工具服务 — 让 AI 可以查询系统实际数据
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiToolsService {

    private final TransportTaskMapper taskMapper;
    private final VehicleMapper vehicleMapper;
    private final DriverMapper driverMapper;
    private final SettlementMapper settlementMapper;
    private final CostConfigMapper costConfigMapper;

    /**
     * 根据任务编号查询任务状态
     */
    public String getTaskStatusByNo(String taskNo) {
        TransportTask task = taskMapper.selectOne(
            new LambdaQueryWrapper<TransportTask>().eq(TransportTask::getTaskNo, taskNo)
        );
        if (task == null) return "未找到任务编号为 " + taskNo + " 的任务";
        return formatTaskBrief(task);
    }

    /**
     * 根据ID查询任务详情
     */
    public String getTaskById(Long taskId) {
        TransportTask task = taskMapper.selectById(taskId);
        if (task == null) return "未找到ID为 " + taskId + " 的任务";
        return formatTaskDetail(task);
    }

    /**
     * 查询某状态的运输任务列表
     */
    public String listTasksByStatus(String status) {
        List<TransportTask> tasks = taskMapper.selectList(
            new LambdaQueryWrapper<TransportTask>()
                .eq(TransportTask::getStatus, status)
                .orderByDesc(TransportTask::getCreateTime)
                .last("LIMIT 10")
        );
        if (tasks.isEmpty()) return "当前没有" + status + "状态的任务";
        return tasks.stream().map(this::formatTaskBrief).collect(Collectors.joining("\n"));
    }

    /**
     * 查询所有任务概览统计
     */
    public String getTaskOverview() {
        Long total = taskMapper.selectCount(null);
        Long pending = taskMapper.selectCount(new LambdaQueryWrapper<TransportTask>().eq(TransportTask::getStatus, "待发货"));
        Long inTransit = taskMapper.selectCount(new LambdaQueryWrapper<TransportTask>().eq(TransportTask::getStatus, "运输中"));
        Long delivered = taskMapper.selectCount(new LambdaQueryWrapper<TransportTask>().eq(TransportTask::getStatus, "已送达"));
        return String.format("任务总览：共 %d 个任务，待发货 %d 个，运输中 %d 个，已送达 %d 个",
            total, pending, inTransit, delivered);
    }

    /**
     * 计算任务费用
     */
    public String calculateTaskCost(Long taskId) {
        TransportTask task = taskMapper.selectById(taskId);
        if (task == null) return "未找到ID为 " + taskId + " 的任务";
        CostConfig config = costConfigMapper.selectOne(
            new LambdaQueryWrapper<CostConfig>().orderByDesc(CostConfig::getCreateTime).last("LIMIT 1")
        );
        BigDecimal distanceFee = BigDecimal.ZERO;
        BigDecimal weightFee = BigDecimal.ZERO;
        if (task.getDistanceKm() != null && config != null) {
            distanceFee = task.getDistanceKm().multiply(config.getDistanceRate());
        }
        if (task.getGoodsWeight() != null && config != null) {
            weightFee = task.getGoodsWeight().multiply(config.getWeightRate());
        }
        BigDecimal totalCost = (task.getBaseFreight() != null ? task.getBaseFreight() : BigDecimal.ZERO)
            .add(distanceFee).add(weightFee);
        if (task.getTotalCost() != null) totalCost = task.getTotalCost();
        return String.format("任务 #%d（%s）费用：基础运费 ¥%s，距离费用 ¥%s，重量费用 ¥%s，总费用 ¥%s",
            taskId, task.getGoodsName(),
            task.getBaseFreight(), distanceFee, weightFee, totalCost);
    }

    /**
     * 查询车辆状态
     */
    public String getVehicleStatus(String plateNumber) {
        Vehicle v = vehicleMapper.selectOne(
            new LambdaQueryWrapper<Vehicle>().eq(Vehicle::getPlateNumber, plateNumber)
        );
        if (v == null) return "未找到车牌号为 " + plateNumber + " 的车辆";
        return String.format("车辆 %s（%s %s），载重 %skg，当前状态：%s",
            v.getPlateNumber(), v.getModel(), v.getVehicleType(),
            v.getMaxLoadKg(), v.getStatus());
    }

    /**
     * 查询所有空闲车辆
     */
    public String listAvailableVehicles() {
        List<Vehicle> vehicles = vehicleMapper.selectList(
            new LambdaQueryWrapper<Vehicle>().eq(Vehicle::getStatus, "空闲")
        );
        if (vehicles.isEmpty()) return "当前没有空闲车辆";
        return vehicles.stream()
            .map(v -> String.format("%s（%s，载重 %skg）", v.getPlateNumber(), v.getModel(), v.getMaxLoadKg()))
            .collect(Collectors.joining("，"));
    }

    /**
     * 查询司机状态
     */
    public String getDriverStatus(String name) {
        List<Driver> drivers = driverMapper.selectList(
            new LambdaQueryWrapper<Driver>().like(Driver::getName, name)
        );
        if (drivers.isEmpty()) return "未找到姓名为 " + name + " 的司机";
        return drivers.stream()
            .map(d -> String.format("%s（%s），状态：%s", d.getName(), d.getCompany(), d.getStatus()))
            .collect(Collectors.joining("，"));
    }

    /**
     * 查询结算信息
     */
    public String getSettlementInfo(Long taskId) {
        Settlement s = settlementMapper.selectOne(
            new LambdaQueryWrapper<Settlement>().eq(Settlement::getTaskId, taskId)
        );
        if (s == null) return "任务 #" + taskId + " 暂无结算单";
        return String.format("任务 #%d 结算单 %s：总金额 ¥%s，状态：%s",
            taskId, s.getSettlementNo(), s.getTotalAmount(),
            s.getSettled() == 1 ? "已结算" : "未结算");
    }

    /**
     * 查询结算汇总
     */
    public String getSettlementOverview() {
        List<Settlement> list = settlementMapper.selectList(null);
        if (list.isEmpty()) return "暂无结算记录";
        BigDecimal total = list.stream().map(Settlement::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        long settled = list.stream().filter(s -> s.getSettled() == 1).count();
        return String.format("共 %d 笔结算单，总金额 ¥%s，已结算 %d 笔，未结算 %d 笔",
            list.size(), total, settled, list.size() - settled);
    }

    /**
     * 查询系统帮助信息
     */
    public String getHelpInfo(String topic) {
        return switch (topic) {
            case "运输流程" -> "运输任务流程：管理员创建任务(待发货) → 分配司机和车辆 → 运输公司开始运输(运输中) → 运输公司确认送达(已送达) → 管理员生成结算单并确认结算";
            case "费用计算" -> "费用计算公式：基础运费 + 运输距离(km) × 距离费率(默认2元/km) + 货物重量(kg) × 重量费率(默认1元/kg)。不同类型的货物有不同的重量费率：电子产品5元/kg，医疗器械8元/kg，食品饮料3元/kg，日用品2元/kg，服装2.5元/kg，图书1.5元/kg，建材4元/kg，家具6元/kg";
            case "车辆分配" -> "车辆分配规则：管理员在任务详情页为待发货任务分配司机和车辆。系统会根据货物重量自动筛选载重量足够的车辆。分配后车辆和司机状态变为'运输中'";
            case "报表导出" -> "报表导出方法：在报表统计页面选择月份，点击'导出任务报表'或'导出结算报表'即可下载Excel文件。报表包含任务编号、货物名称、状态、费用等详细数据";
            default -> "可以咨询以下话题：运输流程、费用计算、车辆分配、报表导出。也可以查询具体任务状态、车辆司机信息、费用明细等";
        };
    }

    // ========== 格式化方法 ==========

    private String formatTaskBrief(TransportTask t) {
        return String.format("任务 #%d %s：%s，%s → %s，%s，状态：%s",
            t.getId(), t.getTaskNo(), t.getGoodsName(),
            t.getFromAddress(), t.getToAddress(),
            t.getTransportCompany(), t.getStatus());
    }

    private String formatTaskDetail(TransportTask t) {
        return String.format("任务编号：%s\n货物：%s（%s）\n重量：%skg\n发货：%s\n收货：%s\n公司：%s\n距离：%skm\n费用：¥%s\n状态：%s\n司机ID：%s\n车辆ID：%s",
            t.getTaskNo(), t.getGoodsName(), t.getGoodsType(),
            t.getGoodsWeight(), t.getFromAddress(), t.getToAddress(),
            t.getTransportCompany(), t.getDistanceKm(),
            t.getTotalCost() != null ? t.getTotalCost() : "未计算",
            t.getStatus(), t.getDriverId(), t.getVehicleId());
    }
}
