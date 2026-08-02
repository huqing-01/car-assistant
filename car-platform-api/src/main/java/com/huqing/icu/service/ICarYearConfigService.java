package com.huqing.icu.service;

import com.huqing.common.base.PagingDto;
import com.huqing.icu.model.entity.CarYearConfig;
import com.huqing.icu.model.req.CarYearConfigListQueryReq;
import com.huqing.icu.model.req.CarYearConfigSaveReq;

import java.util.List;

public interface ICarYearConfigService {

    Integer save(CarYearConfigSaveReq saveReq);

    Integer delete(List<Long> idList);

    Integer updateStatus(Long id);

    PagingDto<CarYearConfig> queryList(CarYearConfigListQueryReq queryReq);
}
