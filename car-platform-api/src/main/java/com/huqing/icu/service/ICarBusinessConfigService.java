package com.huqing.icu.service;

import com.huqing.common.base.PagingDto;
import com.huqing.icu.model.entity.CarBusinessConfig;
import com.huqing.icu.model.req.CarBusinessConfigListQueryReq;
import com.huqing.icu.model.req.CarBusinessConfigSaveReq;

import java.util.List;

public interface ICarBusinessConfigService {

    PagingDto<CarBusinessConfig> queryList(CarBusinessConfigListQueryReq queryReq);

    Integer saveOrUpdate(CarBusinessConfigSaveReq saveReq);

    Integer delete(List<Long> idList);

    Integer open(Long id);
}
