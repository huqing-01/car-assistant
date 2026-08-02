package com.huqing.icu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huqing.icu.model.entity.CarExpenseRecord;
import org.apache.ibatis.annotations.Param;

public interface CarExpenseRecordMapper extends BaseMapper<CarExpenseRecord> {

    CarExpenseRecord selectByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
