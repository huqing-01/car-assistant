package com.huqing.icu.service.impl;

import com.huqing.common.base.PagingDto;
import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.enums.OpenStatusEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.CopyUtils;
import com.huqing.common.utils.PageUtils;
import com.huqing.icu.mapper.CarBrandConfigMapper;
import com.huqing.icu.mapper.CarSeriesConfigMapper;
import com.huqing.icu.mapper.UserCarMapper;
import com.huqing.icu.model.entity.CarBrandConfig;
import com.huqing.icu.model.entity.CarSeriesConfig;
import com.huqing.icu.model.req.CarSeriesConfigListQueryReq;
import com.huqing.icu.model.req.CarSeriesConfigSaveReq;
import com.huqing.icu.service.ICarSeriesConfigService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * @Description 车系接口实现类
 * @Author huqing
 * @Date 2026/6/30 20:54
 **/
@Service
public class CarSeriesConfigServiceImpl implements ICarSeriesConfigService {

    @Resource
    private CarSeriesConfigMapper carSeriesConfigMapper;
    @Resource
    private CarBrandConfigMapper carBrandConfigMapper;
    @Resource
    private UserCarMapper userCarMapper;

    /**
     * 新增或修改车系配置
     *
     * @param saveReq
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer save(CarSeriesConfigSaveReq saveReq) {

        CarSeriesConfig config = CopyUtils.copy(saveReq, CarSeriesConfig.class);

        // 查询品牌是否存在
        CarBrandConfig carBrandConfig = carBrandConfigMapper.selectById(saveReq.getBrandId());
        if (carBrandConfig == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_HAS_EXIST.getCode(), "品牌不存在，请检查");
        }

        if (config.getId() == null) {
            carSeriesConfigMapper.insert(config);
        } else {
            carSeriesConfigMapper.updateById(config);
        }

        return 1;
    }

    /**
     * 删除车系
     *
     * @param idList
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer delete(List<Long> idList) {
        // 先得查看有没有用户的汽车绑定了这个车系，如果绑定了，则不能随便删
        for (Long id : idList) {
            CarSeriesConfig carBrandConfig = carSeriesConfigMapper.selectById(id);
            Integer num = userCarMapper.selectNumBySeriesId(id);
            if (num > 0) {
                throw new BusinessException(BusinessResponseCodeEnum.DATA_HAS_EXIST.getCode(), "已有 " + num + " 辆车关联了 " + carBrandConfig.getSeriesName() + " 不能删除");
            }
            carSeriesConfigMapper.deleteById(id);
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
        CarSeriesConfig carSeriesConfig = carSeriesConfigMapper.selectById(id);
        if (carSeriesConfig == null) {
            throw new BusinessException(BusinessResponseCodeEnum.PARAMETER_INVALID.getCode(), "车系不存在，请检查");
        }
        Integer newStatus = OpenStatusEnum.getOppositeCode(carSeriesConfig.getStatus());
        carSeriesConfigMapper.updateStatus(id, newStatus);
        return 1;
    }

    /**
     * 查询车系列表
     *
     * @param queryReq
     * @return
     */
    @Override
    public PagingDto<CarSeriesConfig> queryList(CarSeriesConfigListQueryReq queryReq) {
        Integer startIndex = PageUtils.getPageStartIndex(queryReq.getPageIndex(), queryReq.getPageSize());
        Integer count = carSeriesConfigMapper.getNumByCondition(queryReq.getBrandId(), queryReq.getSeriesName());
        if (count == 0) {
            return new PagingDto<>(Collections.emptyList(), 0, 0);
        }
        List<CarSeriesConfig> configList = carSeriesConfigMapper.selectByCondition(queryReq.getBrandId(), queryReq.getSeriesName(), startIndex, queryReq.getPageSize());
        return new PagingDto<>(configList, PageUtils.getTotalPage(count, queryReq.getPageSize()), count);
    }
}
