package com.huqing.icu.service.impl;

import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.CopyUtils;
import com.huqing.icu.mapper.CarBusinessConfigMapper;
import com.huqing.icu.mapper.CarChargeRecordMapper;
import com.huqing.icu.model.entity.CarBusinessConfig;
import com.huqing.icu.model.entity.CarChargeRecord;
import com.huqing.icu.model.req.CarChargeRecordSaveReq;
import com.huqing.icu.service.ICarChargeRecordService;
import com.huqing.icu.service.ICarExpenseRecordService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description 充电记录相关接口
 * @Author huqing
 * @Date 2026/6/20 15:38
 **/
@Service
public class CarChargeRecordServiceImpl implements ICarChargeRecordService {

    @Autowired
    private ICarExpenseRecordService iCarExpenseRecordService;
    @Resource
    private CarChargeRecordMapper carChargeRecordMapper;
    @Resource
    private CarBusinessConfigMapper carBusinessConfigMapper;


    /**
     * 新增或修改充电记录
     *
     * @param saveReq
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer save(CarChargeRecordSaveReq saveReq) {

        CarBusinessConfig carBusinessConfig = carBusinessConfigMapper.selectById(saveReq.getChargePlatformId());
        if (carBusinessConfig == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "充电渠道不存在，请检查");
        }

        // 新增消费记录
        Long mainId = iCarExpenseRecordService.save(saveReq);

        // 保存充电记录
        CarChargeRecord carChargeRecord = CopyUtils.copy(saveReq, CarChargeRecord.class);
        carChargeRecord.setExpenseRecordId(mainId);
        carChargeRecordMapper.insert(carChargeRecord);
        return 1;
    }

    /**
     * 删除充电记录
     *
     * @param id
     * @param userId
     * @return
     */
    @Override
    public Integer delete(Long id, Long userId) {

        CarChargeRecord carChargeRecord = carChargeRecordMapper.selectByIdAndUserId(id, userId);
        if (carChargeRecord == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "充电记录不存在，请检查");
        }

        // 删除主表中的消费记录
        iCarExpenseRecordService.delete(carChargeRecord.getExpenseRecordId(), userId);

        // 删除充电记录
        carChargeRecordMapper.deleteById(id);
        return 1;
    }
}
