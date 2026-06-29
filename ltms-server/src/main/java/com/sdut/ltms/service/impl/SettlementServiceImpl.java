package com.sdut.ltms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sdut.ltms.common.BusinessException;
import com.sdut.ltms.common.enums.TaskStatus;
import com.sdut.ltms.entity.*;
import com.sdut.ltms.mapper.*;
import com.sdut.ltms.service.SettlementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SettlementServiceImpl extends ServiceImpl<SettlementMapper, Settlement> implements SettlementService {

    private final SettlementMapper settlementMapper;
    private final TransportTaskMapper taskMapper;
    private final CostConfigMapper costConfigMapper;
    private final UserMapper userMapper;

    @Override
    public BigDecimal calculateCost(Long taskId) {
        TransportTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException(404, "运输任务不存在");
        }

        if (task.getDistanceKm() == null || task.getGoodsWeight() == null) {
            throw new BusinessException(400, "缺少计费所需信息（运输距离或货物重量），请先完善任务信息");
        }

        // 获取当前费率
        CostConfig config = getCurrentRate();
        if (config == null) {
            throw new BusinessException(500, "未配置费率信息，请联系管理员");
        }

        BigDecimal baseFreight = task.getBaseFreight() != null ? task.getBaseFreight() : BigDecimal.ZERO;
        BigDecimal distanceFee = task.getDistanceKm().multiply(config.getDistanceRate()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal weightFee = task.getGoodsWeight().multiply(config.getWeightRate()).setScale(2, RoundingMode.HALF_UP);

        BigDecimal total = baseFreight.add(distanceFee).add(weightFee);

        // 异常费用检查
        if (total.compareTo(new BigDecimal("100000")) > 0) {
            throw new BusinessException(1001, "费用异常（超过10万元），请联系管理员审核");
        }

        // 保存费用到任务
        task.setTotalCost(total);
        taskMapper.updateById(task);

        return total;
    }

    @Override
    @Transactional
    public Settlement generateSettlement(Long taskId) {
        TransportTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException(404, "运输任务不存在");
        }

        // 只有"已送达"的任务可以生成结算单
        if (!TaskStatus.DELIVERED.getDisplayName().equals(task.getStatus())) {
            throw new BusinessException(1001, "只能为已送达的任务生成结算单");
        }

        // 检查是否已有结算单
        Long count = settlementMapper.selectCount(
                new LambdaQueryWrapper<Settlement>().eq(Settlement::getTaskId, taskId)
        );
        if (count > 0) {
            throw new BusinessException(1001, "该任务已生成结算单");
        }

        // 先计算费用
        BigDecimal totalCost = task.getTotalCost();
        if (totalCost == null) {
            totalCost = calculateCost(taskId);
        }

        CostConfig config = getCurrentRate();

        Settlement settlement = new Settlement();
        settlement.setSettlementNo(generateSettlementNo());
        settlement.setTaskId(taskId);
        settlement.setBaseFreight(task.getBaseFreight() != null ? task.getBaseFreight() : BigDecimal.ZERO);
        settlement.setDistanceFee(
                task.getDistanceKm() != null && config != null
                        ? task.getDistanceKm().multiply(config.getDistanceRate()).setScale(2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO
        );
        settlement.setWeightFee(
                task.getGoodsWeight() != null && config != null
                        ? task.getGoodsWeight().multiply(config.getWeightRate()).setScale(2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO
        );
        settlement.setTotalAmount(totalCost);
        settlement.setSettled(0);

        settlementMapper.insert(settlement);
        return settlement;
    }

    @Override
    @Transactional
    public Settlement confirmSettlement(Long settlementId) {
        Settlement settlement = settlementMapper.selectById(settlementId);
        if (settlement == null) {
            throw new BusinessException(404, "结算单不存在");
        }
        if (settlement.getSettled() == 1) {
            throw new BusinessException(1001, "该结算单已确认");
        }

        settlement.setSettled(1);
        settlement.setSettledTime(LocalDateTime.now());
        settlementMapper.updateById(settlement);
        return settlement;
    }

    @Override
    public Page<Settlement> listSettlements(Integer page, Integer size, Integer settled) {
        LambdaQueryWrapper<Settlement> wrapper = new LambdaQueryWrapper<>();
        if (settled != null) {
            wrapper.eq(Settlement::getSettled, settled);
        }
        // 公司用户只看自己公司的结算单
        filterByCompany(wrapper);
        wrapper.orderByDesc(Settlement::getCreateTime);
        return settlementMapper.selectPage(new Page<>(page, size), wrapper);
    }

    /**
     * 公司用户只看自己公司的结算单
     */
    private void filterByCompany(LambdaQueryWrapper<Settlement> wrapper) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null) return;
            boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            if (isAdmin) return;
            Long userId = (Long) auth.getPrincipal();
            User user = userMapper.selectById(userId);
            if (user == null) return;
            // 查询该公司所有任务的ID
            List<TransportTask> companyTasks = taskMapper.selectList(
                new LambdaQueryWrapper<TransportTask>()
                    .eq(TransportTask::getTransportCompany, user.getRealName())
            );
            List<Long> taskIds = companyTasks.stream().map(TransportTask::getId).collect(Collectors.toList());
            if (taskIds.isEmpty()) {
                wrapper.eq(Settlement::getId, -1L); // 无数据
            } else {
                wrapper.in(Settlement::getTaskId, taskIds);
            }
        } catch (Exception e) {
            log.warn("结算单公司过滤失败，返回全部数据", e);
        }
    }

    /**
     * 获取当前生效的费率配置
     */
    private CostConfig getCurrentRate() {
        return costConfigMapper.selectOne(
                new LambdaQueryWrapper<CostConfig>()
                        .isNull(CostConfig::getEffectiveTo)
                        .orderByDesc(CostConfig::getCreateTime)
                        .last("LIMIT 1")
        );
    }

    private String generateSettlementNo() {
        return "JS" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + String.format("%05d", System.currentTimeMillis() % 100000);
    }
}
