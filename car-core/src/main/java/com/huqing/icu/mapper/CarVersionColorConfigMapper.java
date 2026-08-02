package com.huqing.icu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huqing.icu.model.entity.CarVersionColorConfig;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CarVersionColorConfigMapper extends BaseMapper<CarVersionColorConfig> {


    Integer getNumByCondition(@Param("versionId") Long versionId, @Param("colorName") String colorName);

    List<CarVersionColorConfig> selectByCondition(@Param("versionId") Long versionId, @Param("colorName") String colorName, @Param("startIndex") Integer startIndex, @Param("pageSize") Integer pageSize);

    Integer updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
