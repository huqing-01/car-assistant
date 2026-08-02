package com.huqing.icu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huqing.icu.model.entity.CarVersionConfig;
import com.huqing.icu.model.entity.CarYearConfig;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CarVersionConfigMapper extends BaseMapper<CarVersionConfig> {

    Integer getNumByCondition(@Param("yearId") Long yearId, @Param("versionName") String versionName);

    List<CarYearConfig> selectByCondition(@Param("yearId") Long yearId, @Param("versionName") String versionName, @Param("startIndex") Integer startIndex, @Param("pageSize") Integer pageSize);
}

