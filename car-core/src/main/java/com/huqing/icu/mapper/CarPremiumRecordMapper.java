package com.huqing.icu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huqing.icu.model.entity.CarPremiumRecord;
import org.apache.ibatis.annotations.Param;

public interface CarPremiumRecordMapper extends BaseMapper<CarPremiumRecord> {

    CarPremiumRecord selectByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
