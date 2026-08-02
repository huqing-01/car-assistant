package com.huqing.icu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huqing.icu.model.entity.CarMaintainRecord;
import org.apache.ibatis.annotations.Param;

public interface CarMaintainRecordMapper extends BaseMapper<CarMaintainRecord> {

    CarMaintainRecord selectByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

}
