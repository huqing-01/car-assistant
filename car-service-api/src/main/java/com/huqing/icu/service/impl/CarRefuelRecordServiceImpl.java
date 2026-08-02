package com.huqing.icu.service.impl;

import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.CopyUtils;
import com.huqing.icu.mapper.CarRefuelRecordMapper;
import com.huqing.icu.model.entity.CarRefuelRecord;
import com.huqing.icu.model.req.CarRefuelRecordSaveReq;
import com.huqing.icu.service.ICarExpenseRecordService;
import com.huqing.icu.service.ICarRefuelRecordService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description 加油记录实现类
 * @Author huqing
 * @Date 2026/6/20 21:10
 **/
@Service
public class CarRefuelRecordServiceImpl implements ICarRefuelRecordService {

    @Autowired
    private ICarExpenseRecordService iCarExpenseRecordService;
    @Resource
    private CarRefuelRecordMapper carRefuelRecordMapper;

    /**
     * 新增或修改加油记录
     *
     * @param saveReq
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer save(CarRefuelRecordSaveReq saveReq) {

        // 新增消费记录
        Long mainId = iCarExpenseRecordService.save(saveReq);

        // 保存加油记录
        CarRefuelRecord carRefuelRecord = CopyUtils.copy(saveReq, CarRefuelRecord.class);
        carRefuelRecord.setExpenseRecordId(mainId);
        carRefuelRecordMapper.insert(carRefuelRecord);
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
        CarRefuelRecord carRefuelRecord = carRefuelRecordMapper.selectByIdAndUserId(id, userId);
        if (carRefuelRecord == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "充电记录不存在，请检查");
        }

        // 删除主表中的消费记录
        iCarExpenseRecordService.delete(carRefuelRecord.getExpenseRecordId(), userId);

        // 删除加油记录
        carRefuelRecordMapper.deleteById(id);
        return 1;
    }
}
