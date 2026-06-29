package com.sdut.ltms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sdut.ltms.entity.ChatHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ChatHistoryMapper extends BaseMapper<ChatHistory> {

    /**
     * 查询用户的所有会话摘要（每个会话取第一条用户消息作为标题）
     */
    @Select("SELECT session_id, " +
            "MIN(create_time) as first_time, " +
            "MAX(create_time) as last_time, " +
            "(SELECT content FROM chat_history h2 " +
            " WHERE h2.session_id = ch.session_id AND h2.role = 'user' " +
            " ORDER BY h2.create_time ASC LIMIT 1) as title, " +
            "(SELECT COUNT(*) FROM chat_history h3 " +
            " WHERE h3.session_id = ch.session_id) as msg_count " +
            "FROM chat_history ch " +
            "WHERE user_id = #{userId} " +
            "GROUP BY session_id " +
            "ORDER BY MAX(create_time) DESC")
    List<Map<String, Object>> listSessions(Long userId);
}
