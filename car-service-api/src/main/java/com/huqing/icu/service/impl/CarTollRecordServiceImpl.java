package com.huqing.icu.service.impl;

import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.CopyUtils;
import com.huqing.icu.mapper.CarTollRecordMapper;
import com.huqing.icu.model.entity.CarTollRecord;
import com.huqing.icu.model.req.CarTollRecordSaveReq;
import com.huqing.icu.service.ICarExpenseRecordService;
import com.huqing.icu.service.ICarTollRecordService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description 汽车过路费实现类
 * @Author huqing
 * @Date 2026/6/21 13:33
 **/
@Service
public class CarTollRecordServiceImpl implements ICarTollRecordService {

    @Autowired
    private ICarExpenseRecordService iCarExpenseRecordService;
    @Resource
    private CarTollRecordMapper carTollRecordMapper;

    /**
     * 新增或修改过路费
     *
     * @param saveReq
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer save(CarTollRecordSaveReq saveReq) {

        // 新增消费记录
        Long mainId = iCarExpenseRecordService.save(saveReq);

        // 保存过路费记录
        CarTollRecord carTollRecord = CopyUtils.copy(saveReq, CarTollRecord.class);
        carTollRecord.setExpenseRecordId(mainId);
        carTollRecordMapper.insert(carTollRecord);
        return 1;
    }

    /**
     * 删除
     *
     * @param id
     * @param userId
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer delete(Long id, Long userId) {
        CarTollRecord carTollRecord = carTollRecordMapper.selectByIdAndUserId(id, userId);
        if (carTollRecord == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "洗车记录不存在，请检查");
        }

        // 删除主表中的消费记录
        iCarExpenseRecordService.delete(carTollRecord.getExpenseRecordId(), userId);

        // 删除过路费记录
        carTollRecordMapper.deleteById(id);
        return 1;
    }
}
