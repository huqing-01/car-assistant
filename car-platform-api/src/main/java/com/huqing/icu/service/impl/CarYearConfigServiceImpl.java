package com.huqing.icu.service.impl;

import com.huqing.common.base.PagingDto;
import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.enums.OpenStatusEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.CopyUtils;
import com.huqing.common.utils.PageUtils;
import com.huqing.icu.mapper.CarSeriesConfigMapper;
import com.huqing.icu.mapper.CarYearConfigMapper;
import com.huqing.icu.mapper.UserCarMapper;
import com.huqing.icu.model.entity.CarSeriesConfig;
import com.huqing.icu.model.entity.CarYearConfig;
import com.huqing.icu.model.req.CarYearConfigListQueryReq;
import com.huqing.icu.model.req.CarYearConfigSaveReq;
import com.huqing.icu.service.ICarYearConfigService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * @Description 汽车年款接口实现类
 * @Author huqing
 * @Date 2026/6/30 21:22
 **/
@Service
public class CarYearConfigServiceImpl implements ICarYearConfigService {

    @Resource
    private CarYearConfigMapper carYearConfigMapper;
    @Resource
    private CarSeriesConfigMapper carSeriesConfigMapper;
    @Resource
    private UserCarMapper userCarMapper;


    /**
     * 新增或修改汽车年款配置
     *
     * @param saveReq
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer save(CarYearConfigSaveReq saveReq) {

        CarYearConfig config = CopyUtils.copy(saveReq, CarYearConfig.class);

        // 查看车系是否存在
        CarSeriesConfig carSeriesConfig = carSeriesConfigMapper.selectById(saveReq.getSeriesId());
        if (carSeriesConfig == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_HAS_EXIST.getCode(), "车系不存在，请检查");
        }

        if (config.getId() == null) {
            carYearConfigMapper.insert(config);
        } else {
            carYearConfigMapper.updateById(config);
        }
        return 1;
    }

    /**
     * 删除年款
     *
     * @param idList
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer delete(List<Long> idList) {

        // 先得查看有没有用户的汽车绑定了这个年款，如果绑定了，则不能随便删
        for (Long id : idList) {
            CarYearConfig carYearConfig = carYearConfigMapper.selectById(id);
            Integer num = userCarMapper.selectNumByYearId(id);
            if (num > 0) {
                throw new BusinessException(BusinessResponseCodeEnum.DATA_HAS_EXIST.getCode(), "已有 " + num + " 辆车关联了 " + carYearConfig.getYear() + " 不能删除");
            }
            carYearConfigMapper.deleteById(id);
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
        CarYearConfig carYearConfig = carYearConfigMapper.selectById(id);
        if (carYearConfig == null) {
            throw new BusinessException(BusinessResponseCodeEnum.PARAMETER_INVALID.getCode(), "年款不存在，请检查");
        }
        Integer newStatus = OpenStatusEnum.getOppositeCode(carYearConfig.getStatus());
        carYearConfigMapper.updateStatus(id, newStatus);
        return 1;
    }

    /**
     * 查询年款列表
     *
     * @param queryReq
     * @return
     */
    @Override
    public PagingDto<CarYearConfig> queryList(CarYearConfigListQueryReq queryReq) {
        Integer startIndex = PageUtils.getPageStartIndex(queryReq.getPageIndex(), queryReq.getPageSize());
        Integer count = carYearConfigMapper.getNumByCondition(queryReq.getSeriesId(), queryReq.getYear());
        if (count == 0) {
            return new PagingDto<>(Collections.emptyList(), 0, 0);
        }
        List<CarYearConfig> configList = carYearConfigMapper.selectByCondition(queryReq.getSeriesId(), queryReq.getYear(), startIndex, queryReq.getPageSize());
        return new PagingDto<>(configList, PageUtils.getTotalPage(count, queryReq.getPageSize()), count);
    }
}
