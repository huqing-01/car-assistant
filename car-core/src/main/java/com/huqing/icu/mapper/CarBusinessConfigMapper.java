package com.huqing.icu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huqing.icu.model.dto.CarBusinessConfigQueryDto;
import com.huqing.icu.model.entity.CarBusinessConfig;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CarBusinessConfigMapper extends BaseMapper<CarBusinessConfig> {

    Integer getNumByCondition(CarBusinessConfigQueryDto queryDto);

    List<CarBusinessConfig> selectByCondition(CarBusinessConfigQueryDto queryDto);

    Integer updateStatus(@Param("id") Long id, @Param("status") Integer status);

    CarBusinessConfig selectByConfigTypeAndCode(@Param("configType") String configType, String code);
}
