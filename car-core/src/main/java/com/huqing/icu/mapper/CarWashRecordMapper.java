package com.huqing.icu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huqing.icu.model.entity.CarWashRecord;
import org.apache.ibatis.annotations.Param;

public interface CarWashRecordMapper extends BaseMapper<CarWashRecord> {

    CarWashRecord selectByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
