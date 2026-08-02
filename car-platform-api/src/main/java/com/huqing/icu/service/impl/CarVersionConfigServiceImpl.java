package com.huqing.icu.service.impl;

import com.huqing.common.base.PagingDto;
import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.enums.OpenStatusEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.CopyUtils;
import com.huqing.common.utils.PageUtils;
import com.huqing.icu.mapper.CarVersionConfigMapper;
import com.huqing.icu.mapper.CarYearConfigMapper;
import com.huqing.icu.mapper.UserCarMapper;
import com.huqing.icu.model.entity.CarVersionConfig;
import com.huqing.icu.model.entity.CarYearConfig;
import com.huqing.icu.model.req.CarVersionConfigListQueryReq;
import com.huqing.icu.model.req.CarVersionConfigSaveReq;
import com.huqing.icu.service.ICarVersionConfigService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * @Description 车系版本接口实现类
 * @Author huqing
 * @Date 2026/6/30 22:18
 **/
@Service
public class CarVersionConfigServiceImpl implements ICarVersionConfigService {

    @Resource
    private CarVersionConfigMapper carVersionConfigMapper;
    @Resource
    private CarYearConfigMapper carYearConfigMapper;
    @Resource
    private UserCarMapper userCarMapper;

    /**
     * 新增或修改车系版本
     *
     * @param saveReq
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer save(CarVersionConfigSaveReq saveReq) {
        CarVersionConfig config = CopyUtils.copy(saveReq, CarVersionConfig.class);

        // 查看年款是否存在
        CarYearConfig carYearConfig = carYearConfigMapper.selectById(saveReq.getYearId());
        if (carYearConfig == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_HAS_EXIST.getCode(), "年款不存在，请检查");
        }

        if (config.getId() == null) {
            carVersionConfigMapper.insert(config);
        } else {
            carVersionConfigMapper.updateById(config);
        }
        return 1;
    }

    /**
     * 删除版本
     *
     * @param idList
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer delete(List<Long> idList) {

        // 先得查看有没有用户的汽车绑定了这个版本，如果绑定了，则不能随便删
        for (Long id : idList) {
            CarVersionConfig carVersionConfig = carVersionConfigMapper.selectById(id);
            Integer num = userCarMapper.selectNumByVersionId(id);
            if (num > 0) {
                throw new BusinessException(BusinessResponseCodeEnum.DATA_HAS_EXIST.getCode(), "已有 " + num + " 辆车关联了 " + carVersionConfig.getVersionName() + " 不能删除");
            }
            carVersionConfigMapper.deleteById(id);
        }
        return 1;
    }

    /**
     * 修改状态
     *
     * @param id
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer updateStatus(Long id) {
        CarVersionConfig carVersionConfig = carVersionConfigMapper.selectById(id);
        if (carVersionConfig == null) {
            throw new BusinessException(BusinessResponseCodeEnum.PARAMETER_INVALID.getCode(), "版本不存在，请检查");
        }
        Integer newStatus = OpenStatusEnum.getOppositeCode(carVersionConfig.getStatus());
        carVersionConfigMapper.updateStatus(id, newStatus);
        return 1;
    }

    /**
     * 查询版本列表
     *
     * @param queryReq
     * @return
     */
    @Override
    public PagingDto<CarVersionConfig> queryList(CarVersionConfigListQueryReq queryReq) {

        Integer startIndex = PageUtils.getPageStartIndex(queryReq.getPageIndex(), queryReq.getPageSize());
        Integer count = carVersionConfigMapper.getNumByCondition(queryReq.getYearId(), queryReq.getVersionName(), queryReq.getEnergyType());
        if (count == 0) {
            return new PagingDto<>(Collections.emptyList(), 0, 0);
        }
        List<CarVersionConfig> configList = carVersionConfigMapper.selectByCondition(queryReq.getYearId(), queryReq.getVersionName(), queryReq.getEnergyType(), startIndex, queryReq.getPageSize());
        return new PagingDto<>(configList, PageUtils.getTotalPage(count, queryReq.getPageSize()), count);
    }
}
