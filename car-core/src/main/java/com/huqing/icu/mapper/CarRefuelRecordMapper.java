package com.huqing.icu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huqing.icu.model.entity.CarRefuelRecord;
import org.apache.ibatis.annotations.Param;

public interface CarRefuelRecordMapper extends BaseMapper<CarRefuelRecord> {

    CarRefuelRecord selectByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
