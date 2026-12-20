package com.huqing.icu.service;

import com.huqing.icu.model.entity.BizDictItem;

import java.util.List;

public interface IBizDictItemService {

    List<BizDictItem> queryByDictCode(String dictCode);
}
