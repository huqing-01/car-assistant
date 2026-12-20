package com.huqing.icu.service;

import com.huqing.common.base.PagingDto;
import com.huqing.icu.model.entity.UserCarInfo;
import com.huqing.icu.model.req.UserCarInfoListQueryReq;
import com.huqing.icu.model.req.UserCarInfoSaveReq;
import com.huqing.icu.model.vo.UserCarInfoDefaultVo;

public interface IUserCarInfoService {

    Integer save(UserCarInfoSaveReq saveReq);

    PagingDto<UserCarInfo> queryList(UserCarInfoListQueryReq queryReq);

    Integer delete(Long id, Long userId);

    Integer setDefault(Long id, Long userId);

    UserCarInfoDefaultVo queryDefault(Long userId);
}
