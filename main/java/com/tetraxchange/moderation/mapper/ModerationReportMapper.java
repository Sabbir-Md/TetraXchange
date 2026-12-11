package com.tetraxchange.moderation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tetraxchange.common.ModerationReport;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ModerationReportMapper
        extends BaseMapper<ModerationReport> {
}