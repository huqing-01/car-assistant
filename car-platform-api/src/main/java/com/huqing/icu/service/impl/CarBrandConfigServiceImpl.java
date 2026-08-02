package com.huqing.icu.service.impl;

import com.huqing.common.base.PagingDto;
import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.enums.OpenStatusEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.CopyUtils;
import com.huqing.common.utils.PageUtils;
import com.huqing.icu.mapper.CarBrandConfigMapper;
import com.huqing.icu.mapper.UserCarMapper;
import com.huqing.icu.model.entity.CarBrandConfig;
import com.huqing.icu.model.req.CarBrandConfigListQueryReq;
import com.huqing.icu.model.req.CarBrandConfigSaveReq;
import com.huqing.icu.service.ICarBrandConfigService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * @Description 汽车品牌配置的实现类
 * @Author huqing
 * @Date 2026/6/30 19:40
 **/
@Service
public class CarBrandConfigServiceImpl implements ICarBrandConfigService {

    @Resource
    private CarBrandConfigMapper carBrandConfigMapper;
    @Resource
    private UserCarMapper userCarMapper;

    /**
     * 新增或修改汽车品牌
     *
     * @param saveReq
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer save(CarBrandConfigSaveReq saveReq) {
        CarBrandConfig carBrandConfig = CopyUtils.copy(saveReq, CarBrandConfig.class);
        if (carBrandConfig.getId() == null) {
            carBrandConfigMapper.insert(carBrandConfig);
        } else {
            carBrandConfigMapper.updateById(carBrandConfig);
        }
        return 1;
    }

    /**
     * 批量删除
     *
     * @param idList
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer delete(List<Long> idList) {

        // 先得查看有没有用户的汽车绑定了这个品牌，如果绑定了，则不能随便删
        for (Long id : idList) {
            CarBrandConfig carBrandConfig = carBrandConfigMapper.selectById(id);
            Integer num = userCarMapper.selectNumByBrandId(id);
            if (num > 0) {
                throw new BusinessException(BusinessResponseCodeEnum.DATA_HAS_EXIST.getCode(), "已有 " + num + " 辆车关联了 " + carBrandConfig.getBrandName() + " 不能删除");
            }
            carBrandConfigMapper.deleteById(id);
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
        CarBrandConfig carBrandConfig = carBrandConfigMapper.selectById(id);
        Integer newStatus = OpenStatusEnum.getOppositeCode(carBrandConfig.getStatus());
        carBrandConfig.setStatus(newStatus);
        carBrandConfigMapper.updateById(carBrandConfig);
        return 1;
    }

    /**
     * 查询品牌列表
     *
     * @param queryReq
     * @return
     */
    @Override
    public PagingDto<CarBrandConfig> queryList(CarBrandConfigListQueryReq queryReq) {

        Integer startIndex = PageUtils.getPageStartIndex(queryReq.getPageNo(), queryReq.getPageSize());
        Integer count = carBrandConfigMapper.getNumByCondition(queryReq.getBrandName());
        if (count == 0) {
            return new PagingDto<>(Collections.emptyList(), 0, 0);
        }
        List<CarBrandConfig> configList = carBrandConfigMapper.selectByCondition(queryReq.getBrandName(), startIndex, queryReq.getPageSize());
        return new PagingDto<>(configList, PageUtils.getTotalPage(count, queryReq.getPageSize()), count);
    }
}
