package org.example.back_end.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.back_end.entity.User;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}