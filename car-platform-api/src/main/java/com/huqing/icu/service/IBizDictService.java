package com.huqing.icu.service;

import com.huqing.common.base.PagingDto;
import com.huqing.icu.model.entity.BizDict;
import com.huqing.icu.model.req.BizDictListQueryReq;
import com.huqing.icu.model.req.BizDictSaveReq;

import java.util.List;

public interface IBizDictService {

    Integer save(BizDictSaveReq saveReq);

    PagingDto<BizDict> queryList(BizDictListQueryReq queryReq);

    Integer updateStatus(Long id);

    Integer delete(List<Long> idList);
}
