package com.huqing.icu.service;

import com.huqing.common.base.PagingDto;
import com.huqing.icu.model.entity.CarSeriesConfig;
import com.huqing.icu.model.req.CarSeriesConfigListQueryReq;
import com.huqing.icu.model.req.CarSeriesConfigSaveReq;

import java.util.List;

public interface ICarSeriesConfigService {

    Integer save(CarSeriesConfigSaveReq saveReq);

    Integer delete(List<Long> idList);

    Integer updateStatus(Long id);

    PagingDto<CarSeriesConfig> queryList(CarSeriesConfigListQueryReq queryReq);
}
