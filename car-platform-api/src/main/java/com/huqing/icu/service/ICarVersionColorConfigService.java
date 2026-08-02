package com.huqing.icu.service;

import com.huqing.common.base.PagingDto;
import com.huqing.icu.model.entity.CarVersionColorConfig;
import com.huqing.icu.model.req.CarVersionColorConfigListQueryReq;
import com.huqing.icu.model.req.CarVersionColorConfigSaveReq;

import java.util.List;

public interface ICarVersionColorConfigService {

    Integer save(CarVersionColorConfigSaveReq saveReq);

    Integer delete(List<Long> idList);

    Integer updateStatus(Long id);

    PagingDto<CarVersionColorConfig> queryList(CarVersionColorConfigListQueryReq queryReq);
}
