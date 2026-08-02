package com.huqing.icu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huqing.icu.model.entity.CarChargeRecord;
import org.apache.ibatis.annotations.Param;

public interface CarChargeRecordMapper extends BaseMapper<CarChargeRecord> {

    CarChargeRecord selectByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

}
