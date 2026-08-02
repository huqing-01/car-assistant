package com.huqing.icu.service.impl;

import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.CopyUtils;
import com.huqing.icu.mapper.CarBusinessConfigMapper;
import com.huqing.icu.mapper.CarMaintainRecordMapper;
import com.huqing.icu.model.entity.CarBusinessConfig;
import com.huqing.icu.model.entity.CarMaintainRecord;
import com.huqing.icu.model.req.CarMaintainRecordSaveReq;
import com.huqing.icu.service.ICarExpenseRecordService;
import com.huqing.icu.service.ICarMaintainRecordService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description 汽车保养记录实现类
 * @Author huqing
 * @Date 2026/6/20 21:30
 **/
@Service
public class CarMaintainRecordServiceImpl implements ICarMaintainRecordService {

    @Autowired
    private ICarExpenseRecordService iCarExpenseRecordService;
    @Resource
    private CarMaintainRecordMapper carMaintainRecordMapper;
    @Resource
    private CarBusinessConfigMapper carBusinessConfigMapper;


    /**
     * 新增或修改保养记录
     *
     * @param saveReq
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer save(CarMaintainRecordSaveReq saveReq) {

        CarBusinessConfig carBusinessConfig = carBusinessConfigMapper.selectById(saveReq.getMaintainItemId());
        if (carBusinessConfig == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "保养项目不存在，请检查");
        }

        // 新增消费记录
        Long mainId = iCarExpenseRecordService.save(saveReq);

        // 保存保养记录
        CarMaintainRecord carMaintainRecord = CopyUtils.copy(saveReq, CarMaintainRecord.class);
        carMaintainRecord.setExpenseRecordId(mainId);
        carMaintainRecord.setMaintainItemName(carBusinessConfig.getName());
        carMaintainRecordMapper.insert(carMaintainRecord);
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
        CarMaintainRecord carMaintainRecord = carMaintainRecordMapper.selectByIdAndUserId(id, userId);
        if (carMaintainRecord == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "保养记录不存在，请检查");
        }

        // 删除主表中的消费记录
        iCarExpenseRecordService.delete(carMaintainRecord.getExpenseRecordId(), userId);

        // 删除保养记录
        carMaintainRecordMapper.deleteById(id);
        return 1;
    }
}
