package com.sdut.ltms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sdut.ltms.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
