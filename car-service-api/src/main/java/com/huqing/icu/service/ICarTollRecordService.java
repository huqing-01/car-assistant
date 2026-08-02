package com.huqing.icu.service;

import com.huqing.icu.model.req.CarTollRecordSaveReq;

public interface ICarTollRecordService {

    Integer save(CarTollRecordSaveReq saveReq);

    Integer delete(Long id, Long userId);
}
