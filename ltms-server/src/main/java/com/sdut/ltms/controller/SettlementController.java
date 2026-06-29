package com.sdut.ltms.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sdut.ltms.common.R;
import com.sdut.ltms.entity.Settlement;
import com.sdut.ltms.service.SettlementService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/settlements")
@RequiredArgsConstructor
public class SettlementController {

    private final SettlementService settlementService;

    /**
     * 计算运输费用
     */
    @PostMapping("/calculate/{taskId}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Map<String, BigDecimal>> calculateCost(@PathVariable Long taskId) {
        BigDecimal cost = settlementService.calculateCost(taskId);
        return R.ok("费用计算完成", Map.of("totalCost", cost));
    }

    /**
     * 生成结算单
     */
    @PostMapping("/generate/{taskId}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Settlement> generateSettlement(@PathVariable Long taskId) {
        Settlement settlement = settlementService.generateSettlement(taskId);
        return R.ok("结算单生成成功", settlement);
    }

    /**
     * 确认结算
     */
    @PutMapping("/{id}/confirm")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Settlement> confirmSettlement(@PathVariable Long id) {
        Settlement settlement = settlementService.confirmSettlement(id);
        return R.ok("结算确认成功", settlement);
    }

    /**
     * 结算单列表
     */
    @GetMapping
    public R<Page<Settlement>> listSettlements(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer settled) {
        Page<Settlement> result = settlementService.listSettlements(page, size, settled);
        return R.ok(result);
    }

    /**
     * 结算单详情
     */
    @GetMapping("/{id}")
    public R<Settlement> getSettlement(@PathVariable Long id) {
        Settlement settlement = settlementService.getById(id);
        if (settlement == null) {
            return R.notFound("结算单不存在");
        }
        return R.ok(settlement);
    }
}
