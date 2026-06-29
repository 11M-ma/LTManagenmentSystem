package com.sdut.ltms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sdut.ltms.entity.*;
import com.sdut.ltms.mapper.*;
import com.sdut.ltms.service.AiChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.*;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatServiceImpl implements AiChatService {

    private final ChatClient chatClient;
    private final ChatHistoryMapper chatHistoryMapper;
    private final TransportTaskMapper taskMapper;
    private final VehicleMapper vehicleMapper;
    private final DriverMapper driverMapper;
    private final SettlementMapper settlementMapper;

    private static final int MAX_HISTORY_ROUNDS = 5;

    @Override
    public Flux<String> chat(String sessionId, Long userId, String message, String role, String company) {
        saveMessage(sessionId, userId, "user", message);
        List<Message> contextMessages = buildContext(sessionId, message, role, company);

        try {
            return chatClient.prompt()
                    .messages(contextMessages)
                    .stream()
                    .content()
                    .doOnError(e -> log.error("AI服务调用失败", e));
        } catch (Exception e) {
            log.error("AI服务调用异常", e);
            return Flux.just("智能问答服务暂时不可用，请稍后再试。");
        }
    }

    @Override
    public String chatSync(String sessionId, Long userId, String message, String role, String company) {
        saveMessage(sessionId, userId, "user", message);

        List<Message> contextMessages = buildContext(sessionId, message, role, company);

        try {
            String response = chatClient.prompt()
                    .messages(contextMessages)
                    .call()
                    .content();

            saveMessage(sessionId, userId, "assistant", response);
            return response;
        } catch (Exception e) {
            log.error("AI服务调用失败", e);
            String fallback = "智能问答服务暂时不可用，请稍后再试。如需查询运输任务状态或费用信息，请使用系统其他功能模块。";
            saveMessage(sessionId, userId, "assistant", fallback);
            return fallback;
        }
    }

    @Override
    public List<ChatHistory> getHistory(String sessionId, int limit) {
        return chatHistoryMapper.selectList(
                new LambdaQueryWrapper<ChatHistory>()
                        .eq(ChatHistory::getSessionId, sessionId)
                        .orderByDesc(ChatHistory::getCreateTime)
                        .last("LIMIT " + limit)
        );
    }

    @Override
    public List<Map<String, Object>> listSessions(Long userId) {
        return chatHistoryMapper.listSessions(userId);
    }

    /**
     * 构建动态系统提示词（根据角色过滤数据）
     */
    private String buildSystemPrompt(String role, String company) {
        try {
            boolean isAdmin = "ADMIN".equals(role);

            // 一次GROUP BY查询替代4次独立COUNT（带公司过滤）
            QueryWrapper<TransportTask> taskGroupWrapper = new QueryWrapper<>();
            taskGroupWrapper.select("status", "count(*) as cnt").groupBy("status");
            if (!isAdmin && company != null) {
                taskGroupWrapper.eq("transport_company", company);
            }
            Map<String, Long> taskStatusCounts = taskMapper.selectMaps(taskGroupWrapper).stream()
                    .collect(Collectors.toMap(
                            m -> (String) m.get("status"),
                            m -> ((Number) m.get("cnt")).longValue()
                    ));
            long totalTasks = taskStatusCounts.values().stream().mapToLong(Long::longValue).sum();
            long pendingTasks = taskStatusCounts.getOrDefault("待发货", 0L);
            long inTransitTasks = taskStatusCounts.getOrDefault("运输中", 0L);
            long deliveredTasks = taskStatusCounts.getOrDefault("已送达", 0L);

            // 一次GROUP BY查询替代2次独立COUNT（车辆）
            QueryWrapper<Vehicle> vehicleGroupWrapper = new QueryWrapper<>();
            vehicleGroupWrapper.select("status", "count(*) as cnt").groupBy("status");
            if (!isAdmin && company != null) {
                vehicleGroupWrapper.eq("owner_company", company);
            }
            Map<String, Long> vehicleStatusCounts = vehicleMapper.selectMaps(vehicleGroupWrapper).stream()
                    .collect(Collectors.toMap(
                            m -> (String) m.get("status"),
                            m -> ((Number) m.get("cnt")).longValue()
                    ));
            long totalVehicles = vehicleStatusCounts.values().stream().mapToLong(Long::longValue).sum();
            long idleVehicles = vehicleStatusCounts.getOrDefault("空闲", 0L);

            // 一次GROUP BY查询替代2次独立COUNT（司机）
            QueryWrapper<Driver> driverGroupWrapper = new QueryWrapper<>();
            driverGroupWrapper.select("status", "count(*) as cnt").groupBy("status");
            if (!isAdmin && company != null) {
                driverGroupWrapper.eq("company", company);
            }
            Map<String, Long> driverStatusCounts = driverMapper.selectMaps(driverGroupWrapper).stream()
                    .collect(Collectors.toMap(
                            m -> (String) m.get("status"),
                            m -> ((Number) m.get("cnt")).longValue()
                    ));
            long totalDrivers = driverStatusCounts.values().stream().mapToLong(Long::longValue).sum();
            long idleDrivers = driverStatusCounts.getOrDefault("空闲", 0L);

            // 最近任务
            LambdaQueryWrapper<TransportTask> recentWrapper = new LambdaQueryWrapper<>();
            if (!isAdmin && company != null) {
                recentWrapper.eq(TransportTask::getTransportCompany, company);
            }
            List<TransportTask> recentTasks = taskMapper.selectList(
                recentWrapper.orderByDesc(TransportTask::getCreateTime).last("LIMIT 5"));

            StringBuilder recentInfo = new StringBuilder();
            for (TransportTask t : recentTasks) {
                recentInfo.append(String.format("- #%d %s: %s, %s→%s, %s, 状态:%s\n",
                    t.getId(), t.getTaskNo(), t.getGoodsName(),
                    t.getFromAddress(), t.getToAddress(),
                    t.getTransportCompany(), t.getStatus()));
            }
            if (recentTasks.isEmpty()) recentInfo.append("（暂无）\n");

            // 结算数据：GROUP BY聚合替代全表加载
            BigDecimal totalSettled = BigDecimal.ZERO;
            BigDecimal totalUnsettled = BigDecimal.ZERO;
            try {
                QueryWrapper<Settlement> settleGroupWrapper = new QueryWrapper<>();
                settleGroupWrapper.select("settled", "sum(total_amount) as total")
                        .groupBy("settled");
                List<Map<String, Object>> settleRows = settlementMapper.selectMaps(settleGroupWrapper);
                for (Map<String, Object> row : settleRows) {
                    Object settledVal = row.get("settled");
                    Object totalVal = row.get("total");
                    BigDecimal amount = totalVal != null ? new BigDecimal(totalVal.toString()) : BigDecimal.ZERO;
                    if (Integer.valueOf(1).equals(settledVal)) {
                        totalSettled = amount;
                    } else if (Integer.valueOf(0).equals(settledVal)) {
                        totalUnsettled = amount;
                    }
                }
            } catch (Exception e) {
                log.warn("结算数据统计失败，使用默认值0", e);
            }

            String roleInfo = isAdmin
                ? "你是管理员，可以查看所有运输公司的数据。"
                : "你是" + company + "的运输公司用户，只能查看自己公司的数据。";

            String permissions = isAdmin ? """
                【你的权限 — 管理员】
                - 可以查看所有公司的任务、车辆、司机、结算数据
                - 可以回答任何公司的问题
                - 系统操作（创建任务、分配、结算等）需要在对应页面完成，你只能提供指导
                """ : ("""
                【你的权限 — %s 运输公司】
                - 只能查看 %s 的任务、车辆、司机、结算数据
                - 如果被问到其他公司的问题，回答"您没有权限查看其他公司的数据"
                - 你可以指导如何更新任务状态（开始运输、确认送达）
                - 你不能代替用户操作，只能提供信息和指导
                """).formatted(company, company);

            return """
                你是【物流运输管理系统(LTMS)】的智能助手，专门帮助用户解答物流运输相关问题。

                【你的身份】
                当前对话用户是：%s
                %s

                【能做什么】
                1. 查询数据：告诉你当前的任务数量、任务状态、车辆司机情况、费用信息
                2. 计算费用：根据货物类型、重量、距离估算运输费用
                3. 解答流程：说明如何创建任务、分配司机、更新状态、生成结算单
                4. 解释规则：各公司的运输能力、费率标准、操作规范

                【不能做什么 — 严格禁止】
                1. 不能创建、修改、删除任何数据（任务、车辆、司机、结算单等）
                2. 不能代替用户执行任何操作
                3. 不能向公司用户透露其他公司的数据
                4. 不能回答与物流运输无关的问题（闲聊、编程、天气等）
                遇到以上情况，请礼貌拒绝并引导用户使用系统对应功能页面。

                【当前系统数据 — 仅限%s】
                任务：共%d个（待发货%d / 运输中%d / 已送达%d）
                车辆：%d辆（空闲%d辆） | 司机：%d人（空闲%d人）
                结算：已结算 ¥%s | 未结算 ¥%s
                最近任务：
                %s\
                【费用标准】
                基础运费：顺丰500 | 德邦800 | 京东300 | 中通200 | 圆通200 | 韵达150
                距离费率：2元/km
                物品费率(元/kg)：电子5 | 医疗8 | 食品3 | 日用2 | 服装2.5 | 图书1.5 | 建材4 | 家具6
                公式：预估 = 基础运费 + 距离×2 + 重量×物品费率

                【公司能力】
                顺丰10-5000kg：电子/食品/医疗/日用
                德邦50-10000kg：食品/日用/建材/家具（5000kg+仅建材家具）
                京东1-3000kg：电子/日用/图书/食品
                中通1-500kg：日用/服装/图书/食品
                圆通1-1000kg：日用/服装/图书
                韵达1-300kg：服装/图书/日用

                【操作流程】
                创建任务→分配司机车辆→开始运输→确认送达→计算费用→生成结算单→确认结算
                管理员负责：创建任务、分配资源、费用结算
                运输公司负责：开始运输、确认送达

                请始终用中文回复，简洁准确。不要编造数据，只基于以上信息回答。
                """.formatted(
                    isAdmin ? "管理员（" + company + "）" : company + "运输公司",
                    permissions,
                    isAdmin ? "全部公司" : company,
                    totalTasks, pendingTasks, inTransitTasks, deliveredTasks,
                    totalVehicles, idleVehicles, totalDrivers, idleDrivers,
                    totalSettled, totalUnsettled,
                    recentInfo.toString()
                );
        } catch (Exception e) {
            log.warn("构建系统提示词失败", e);
            return "你是物流运输管理系统的智能助手，请帮助用户解答物流运输相关问题。";
        }
    }

    /**
     * 构建对话上下文（含动态系统提示词）
     */
    private List<Message> buildContext(String sessionId, String currentMessage, String role, String company) {
        List<Message> messages = new ArrayList<>();

        // 系统提示词（含实时数据，按角色过滤）
        messages.add(new SystemMessage(buildSystemPrompt(role, company)));

        // 加载历史对话
        List<ChatHistory> history = chatHistoryMapper.selectList(
                new LambdaQueryWrapper<ChatHistory>()
                        .eq(ChatHistory::getSessionId, sessionId)
                        .orderByAsc(ChatHistory::getCreateTime)
        );

        int start = Math.max(0, history.size() - MAX_HISTORY_ROUNDS * 2 - 1);
        for (int i = start; i < history.size() - 1; i++) {
            ChatHistory msg = history.get(i);
            if ("user".equals(msg.getRole())) {
                messages.add(new UserMessage(msg.getContent()));
            } else {
                messages.add(new AssistantMessage(msg.getContent()));
            }
        }

        messages.add(new UserMessage(currentMessage));
        return messages;
    }

    /**
     * 保存对话消息
     */
    private void saveMessage(String sessionId, Long userId, String role, String content) {
        ChatHistory record = new ChatHistory();
        record.setSessionId(sessionId);
        record.setUserId(userId);
        record.setRole(role);
        record.setContent(content);
        chatHistoryMapper.insert(record);
    }
}
