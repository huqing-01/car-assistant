package com.huqing.icu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huqing.icu.model.entity.CarSeriesConfig;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CarSeriesConfigMapper extends BaseMapper<CarSeriesConfig> {

    Integer getNumByCondition(@Param("brandId") Long brandId, @Param("seriesName") String seriesName);

    List<CarSeriesConfig> selectByCondition(@Param("brandId") Long brandId, @Param("seriesName") String seriesName, @Param("startIndex") Integer startIndex, @Param("pageSize") Integer pageSize);

    Integer updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
