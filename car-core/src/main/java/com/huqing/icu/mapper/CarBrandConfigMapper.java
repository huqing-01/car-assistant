package com.huqing.icu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huqing.icu.model.entity.CarBrandConfig;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CarBrandConfigMapper extends BaseMapper<CarBrandConfig> {

    Integer getNumByCondition(@Param("brandName") String brandName);

    List<CarBrandConfig> selectByCondition(@Param("brandName") String brandName, @Param("startIndex") Integer startIndex, @Param("pageSize") Integer pageSize);
}
