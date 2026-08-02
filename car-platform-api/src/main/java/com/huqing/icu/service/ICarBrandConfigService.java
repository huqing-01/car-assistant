package com.huqing.icu.service;

import com.huqing.common.base.PagingDto;
import com.huqing.icu.model.entity.CarBrandConfig;
import com.huqing.icu.model.req.CarBrandConfigListQueryReq;
import com.huqing.icu.model.req.CarBrandConfigSaveReq;

import java.util.List;

public interface ICarBrandConfigService {

    Integer save(CarBrandConfigSaveReq saveReq);

    Integer delete(List<Long> idList);

    Integer updateStatus(Long id);

    PagingDto<CarBrandConfig> queryList(CarBrandConfigListQueryReq queryReq);
}
