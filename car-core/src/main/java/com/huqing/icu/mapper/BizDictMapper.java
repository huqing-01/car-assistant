package com.huqing.icu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huqing.icu.model.entity.BizDict;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizDictMapper extends BaseMapper<BizDict> {

    Integer getNumByCondition(@Param("dictCode") String dictCode, @Param("dictName") String dictName);

    List<BizDict> selectByCondition(@Param("dictCode") String dictCode, @Param("dictName") String dictName, @Param("startIndex") Integer startIndex, @Param("pageSize") Integer pageSize);

    BizDict selectByDictCode(@Param("dictCode") String dictCode);
}
