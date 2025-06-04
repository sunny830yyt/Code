package com.example.zhihuclone.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.zhihuclone.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}