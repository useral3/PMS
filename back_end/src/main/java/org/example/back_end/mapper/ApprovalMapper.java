package org.example.back_end.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.back_end.entity.Approval;

@Mapper
public interface ApprovalMapper extends BaseMapper<Approval> {
}