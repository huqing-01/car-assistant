package com.huqing.icu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huqing.icu.model.dto.CarExpenseSummaryDto;
import com.huqing.icu.model.dto.CarExpenseTypeStatDto;
import com.huqing.icu.model.entity.CarExpenseRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CarExpenseRecordMapper extends BaseMapper<CarExpenseRecord> {

    CarExpenseRecord selectByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    List<CarExpenseRecord> selectPageByUserId(@Param("userId") Long userId, @Param("startIndex") Integer startIndex, @Param("pageSize") Integer pageSize);

    Integer selectNumByUserId(@Param("userId") Long userId);

    Integer countByUserIdAndCarId(@Param("userId") Long userId, @Param("carId") Long carId);

    CarExpenseSummaryDto selectSummary(@Param("userId") Long userId, @Param("carId") Long carId,
                                       @Param("startDate") String startDate, @Param("endDate") String endDate);

    List<CarExpenseTypeStatDto> selectTypeStat(@Param("userId") Long userId, @Param("carId") Long carId,
                                               @Param("startDate") String startDate, @Param("endDate") String endDate);
}
