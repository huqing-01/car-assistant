package com.huqing.icu.service.impl;

import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.CopyUtils;
import com.huqing.icu.mapper.CarPremiumRecordMapper;
import com.huqing.icu.model.entity.CarPremiumRecord;
import com.huqing.icu.model.req.CarWashRecordSaveReq;
import com.huqing.icu.service.ICarExpenseRecordService;
import com.huqing.icu.service.ICarPremiumRecordService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description 汽车保险记录接口的实现类
 * @Author huqing
 * @Date 2026/6/21 13:14
 **/
@Service
public class CarPremiumRecordServiceImpl implements ICarPremiumRecordService {

    @Autowired
    private ICarExpenseRecordService iCarExpenseRecordService;
    @Resource
    private CarPremiumRecordMapper carPremiumRecordMapper;

    /**
     * 新增或修改保险记录
     *
     * @param saveReq
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer save(CarWashRecordSaveReq saveReq) {
        // 新增消费记录
        Long mainId = iCarExpenseRecordService.save(saveReq);

        // 保存保养记录
        CarPremiumRecord carPremiumRecord = CopyUtils.copy(saveReq, CarPremiumRecord.class);
        carPremiumRecord.setExpenseRecordId(mainId);
        carPremiumRecordMapper.insert(carPremiumRecord);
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

        CarPremiumRecord carPremiumRecord = carPremiumRecordMapper.selectByIdAndUserId(id, userId);
        if (carPremiumRecord == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "保险记录不存在，请检查");
        }

        // 删除主表中的消费记录
        iCarExpenseRecordService.delete(carPremiumRecord.getExpenseRecordId(), userId);

        // 删除保险记录
        carPremiumRecordMapper.deleteById(id);
        return 1;
    }
}
