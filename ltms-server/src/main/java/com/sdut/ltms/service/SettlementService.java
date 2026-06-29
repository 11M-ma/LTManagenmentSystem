package com.sdut.ltms.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sdut.ltms.entity.Settlement;

import java.math.BigDecimal;

public interface SettlementService extends IService<Settlement> {

    /**
     * 计算运输费用
     */
    BigDecimal calculateCost(Long taskId);

    /**
     * 生成结算单
     */
    Settlement generateSettlement(Long taskId);

    /**
     * 确认结算
     */
    Settlement confirmSettlement(Long settlementId);

    /**
     * 分页查询结算单
     */
    Page<Settlement> listSettlements(Integer page, Integer size, Integer settled);
}
