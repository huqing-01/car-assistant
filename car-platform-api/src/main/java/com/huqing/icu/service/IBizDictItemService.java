package com.huqing.icu.service;

import com.huqing.common.base.PagingDto;
import com.huqing.icu.model.entity.BizDictItem;
import com.huqing.icu.model.req.BizDictItemListQueryReq;
import com.huqing.icu.model.req.BizDictItemSaveReq;

import java.util.List;

public interface IBizDictItemService {

    Integer save(BizDictItemSaveReq saveReq);

    PagingDto<BizDictItem> queryList(BizDictItemListQueryReq queryReq);

    Integer updateStatus(Long id);

    Integer delete(List<Long> idList);
}
