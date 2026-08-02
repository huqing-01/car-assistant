package com.huqing.icu.service;

import com.huqing.common.base.PagingDto;
import com.huqing.icu.model.entity.CarVersionConfig;
import com.huqing.icu.model.req.CarVersionConfigListQueryReq;
import com.huqing.icu.model.req.CarVersionConfigSaveReq;

import java.util.List;

public interface ICarVersionConfigService {

    Integer save(CarVersionConfigSaveReq saveReq);

    Integer delete(List<Long> idList);

    Integer updateStatus(Long id);

    PagingDto<CarVersionConfig> queryList(CarVersionConfigListQueryReq queryReq);
}
