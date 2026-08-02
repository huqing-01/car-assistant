package com.huqing.icu.service.impl;

import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.CopyUtils;
import com.huqing.icu.mapper.CarBusinessConfigMapper;
import com.huqing.icu.mapper.CarWashRecordMapper;
import com.huqing.icu.model.entity.CarBusinessConfig;
import com.huqing.icu.model.entity.CarWashRecord;
import com.huqing.icu.model.req.CarWashRecordSaveReq;
import com.huqing.icu.service.ICarExpenseRecordService;
import com.huqing.icu.service.ICarWashRecordService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description 洗车记录实现类
 * @Author huqing
 * @Date 2026/6/20 22:07
 **/
@Service
public class CarWashRecordServiceImpl implements ICarWashRecordService {

    @Autowired
    private ICarExpenseRecordService iCarExpenseRecordService;
    @Resource
    private CarBusinessConfigMapper carBusinessConfigMapper;
    @Resource
    private CarWashRecordMapper carWashRecordMapper;

    /**
     * 新增或修改洗车记录
     *
     * @param saveReq
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer save(CarWashRecordSaveReq saveReq) {

        CarBusinessConfig carBusinessConfig = carBusinessConfigMapper.selectById(saveReq.getWashTypeId());
        if (carBusinessConfig == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "洗车方式不存在，请检查");
        }
        // 新增消费记录
        Long mainId = iCarExpenseRecordService.save(saveReq);

        // 保存洗车记录
        CarWashRecord carWashRecord = CopyUtils.copy(saveReq, CarWashRecord.class);
        carWashRecord.setExpenseRecordId(mainId);
        carWashRecord.setWashTypeName(carBusinessConfig.getName());
        carWashRecordMapper.insert(carWashRecord);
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

        CarWashRecord carWashRecord = carWashRecordMapper.selectByIdAndUserId(id, userId);
        if (carWashRecord == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "洗车记录不存在，请检查");
        }

        // 删除主表中的消费记录
        iCarExpenseRecordService.delete(carWashRecord.getExpenseRecordId(), userId);

        // 删除保养记录
        carWashRecordMapper.deleteById(id);
        return 1;
    }
}
