package com.huqing.icu.service.impl;

import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.CopyUtils;
import com.huqing.icu.mapper.CarBusinessConfigMapper;
import com.huqing.icu.mapper.CarExpenseRecordMapper;
import com.huqing.icu.mapper.UserCarMapper;
import com.huqing.icu.model.entity.CarBusinessConfig;
import com.huqing.icu.model.entity.CarExpenseRecord;
import com.huqing.icu.model.entity.UserCar;
import com.huqing.icu.model.req.CarExpenseRecordSaveReq;
import com.huqing.icu.service.ICarExpenseRecordService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description 汽车消费记录接口实现类
 * @Author huqing
 * @Date 2026/6/20 18:10
 **/
@Service
public class CarExpenseRecordServiceImpl implements ICarExpenseRecordService {

    @Resource
    private CarExpenseRecordMapper carExpenseRecordMapper;
    @Resource
    private UserCarMapper userCarMapper;
    @Resource
    private CarBusinessConfigMapper carBusinessConfigMapper;

    /**
     * 新增消费记录
     *
     * @param saveReq
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long save(CarExpenseRecordSaveReq saveReq) {

        // 查询汽车是否存在
        UserCar userCar = userCarMapper.selectById(saveReq.getUserCarId());
        if (userCar == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "汽车不存在，请检查");
        }

        CarBusinessConfig carBusinessConfig = carBusinessConfigMapper.selectById(saveReq.getExpenseTypeId());
        if (carBusinessConfig == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "费用类型不存在，请检查");
        }

        CarExpenseRecord record = CopyUtils.copy(saveReq, CarExpenseRecord.class);
        record.setExpenseType(carBusinessConfig.getConfigType());
        record.setExpenseTypeCode(carBusinessConfig.getCode());
        record.setExpenseTypeName(carBusinessConfig.getName());
        carExpenseRecordMapper.insert(record);
        return record.getId();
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

        // 先查询这个消费记录是不是本人的
        CarExpenseRecord carExpenseRecord = carExpenseRecordMapper.selectByIdAndUserId(id, userId);
        if (carExpenseRecord == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "你要删除的消费记录不存在，请检查");
        }
        return 1;
    }
}
