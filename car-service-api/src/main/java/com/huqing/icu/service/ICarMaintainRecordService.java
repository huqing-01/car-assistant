package com.huqing.icu.service;

import com.huqing.icu.model.req.CarMaintainRecordSaveReq;

public interface ICarMaintainRecordService {

    Integer save(CarMaintainRecordSaveReq saveReq);

    Integer delete(Long id, Long userId);
}
