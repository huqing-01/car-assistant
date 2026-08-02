package com.huqing.icu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huqing.icu.model.entity.CarYearConfig;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CarYearConfigMapper extends BaseMapper<CarYearConfig> {

    Integer getNumByCondition(@Param("seriesId") Long seriesId, @Param("year") Integer year);

    List<CarYearConfig> selectByCondition(@Param("seriesId") Long seriesId, @Param("year") Integer year, @Param("startIndex") Integer startIndex, @Param("pageSize") Integer pageSize);

    Integer updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
