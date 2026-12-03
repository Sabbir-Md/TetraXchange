package com.tetraxchange.identity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tetraxchange.common.Identity; // Import from common
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IdentityMapper extends BaseMapper<Identity> {
}