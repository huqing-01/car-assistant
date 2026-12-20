package com.huqing.icu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huqing.icu.model.entity.BizDictItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizDictItemMapper extends BaseMapper<BizDictItem> {

    Integer getNumByCondition(@Param("itemCode") String itemCode, @Param("itemName") String itemName);

    List<BizDictItem> selectByCondition(@Param("itemCode") String itemCode, @Param("itemName") String itemName, @Param("startIndex") Integer startIndex, @Param("pageSize") Integer pageSize);

    List<BizDictItem> selectByDictCode(@Param("dictCode") String dictCode);

    BizDictItem selectByDictCodeAndItemCode(@Param("dictCode") String dictCode, @Param("itemCode") String itemCode);
}
