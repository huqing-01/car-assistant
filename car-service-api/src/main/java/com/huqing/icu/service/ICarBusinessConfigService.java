package com.huqing.icu.service;

import com.huqing.common.base.PagingDto;
import com.huqing.icu.model.entity.CarBusinessConfig;

public interface ICarBusinessConfigService {

    PagingDto<CarBusinessConfig> queryList(String configType);
}
