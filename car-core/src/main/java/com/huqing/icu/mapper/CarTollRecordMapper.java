package com.huqing.icu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huqing.icu.model.entity.CarTollRecord;
import org.apache.ibatis.annotations.Param;

public interface CarTollRecordMapper extends BaseMapper<CarTollRecord> {

    CarTollRecord selectByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
