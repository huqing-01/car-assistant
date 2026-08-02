package com.huqing.icu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huqing.icu.model.entity.UserCar;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserCarMapper extends BaseMapper<UserCar> {

    Integer selectNumByBrandId(@Param("brandId") Long brandId);

    Integer selectNumByBrandIds(@Param("brandIdList") List<Long> brandIdList);

    Integer selectNumBySeriesId(@Param("seriesId") Long seriesId);

    Integer selectNumByYearId(@Param("yearId") Long yearId);

    Integer selectNumByVersionId(@Param("versionId") Long versionId);

    Integer selectNumByColorId(@Param("colorId") Long colorId);
}
