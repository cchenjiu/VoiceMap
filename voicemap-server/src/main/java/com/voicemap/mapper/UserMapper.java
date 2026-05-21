package com.voicemap.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.voicemap.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
