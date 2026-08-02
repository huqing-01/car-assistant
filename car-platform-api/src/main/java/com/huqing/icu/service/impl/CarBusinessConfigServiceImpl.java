package com.huqing.icu.service.impl;

import com.huqing.common.base.PagingDto;
import com.huqing.common.enums.OpenStatusEnum;
import com.huqing.common.utils.CopyUtils;
import com.huqing.common.utils.PageUtils;
import com.huqing.icu.mapper.CarBusinessConfigMapper;
import com.huqing.icu.model.dto.CarBusinessConfigQueryDto;
import com.huqing.icu.model.entity.CarBusinessConfig;
import com.huqing.icu.model.req.CarBusinessConfigListQueryReq;
import com.huqing.icu.model.req.CarBusinessConfigSaveReq;
import com.huqing.icu.service.ICarBusinessConfigService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * @Description 车辆业务通用配置相关接口
 * @Author huqing
 * @Date 2026/6/20 14:30
 **/
@Service
public class CarBusinessConfigServiceImpl implements ICarBusinessConfigService {

    @Resource
    private CarBusinessConfigMapper carBusinessConfigMapper;

    /**
     * 查询列表
     *
     * @param queryReq
     * @return
     */
    @Override
    public PagingDto<CarBusinessConfig> queryList(CarBusinessConfigListQueryReq queryReq) {
        Integer startIndex = PageUtils.getPageStartIndex(queryReq.getPageIndex(), queryReq.getPageSize());
        CarBusinessConfigQueryDto queryDto = CopyUtils.copy(queryReq, CarBusinessConfigQueryDto.class);
        queryDto.setStartIndex(startIndex);

        Integer count = carBusinessConfigMapper.getNumByCondition(queryDto);
        if (count == 0) {
            return new PagingDto<>(Collections.emptyList(), 0, 0);
        }
        List<CarBusinessConfig> configList = carBusinessConfigMapper.selectByCondition(queryDto);
        return new PagingDto<>(configList, PageUtils.getTotalPage(count, queryReq.getPageSize()), count);
    }

    /**
     * 新增或修改
     *
     * @param saveReq
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer saveOrUpdate(CarBusinessConfigSaveReq saveReq) {
        CarBusinessConfig config = CopyUtils.copy(saveReq, CarBusinessConfig.class);
        if (saveReq.getId() == null) {
            carBusinessConfigMapper.insert(config);
        } else {
            carBusinessConfigMapper.updateById(config);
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
        carBusinessConfigMapper.deleteBatchIds(idList);
        return 1;
    }

    /**
     * 开启或关闭
     *
     * @param id
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer open(Long id) {
        CarBusinessConfig config = carBusinessConfigMapper.selectById(id);
        Integer status = OpenStatusEnum.OPEN.getCode().equals(config.getStatus()) ? OpenStatusEnum.CLOSE.getCode() : OpenStatusEnum.OPEN.getCode();
        config.setStatus(status);
        carBusinessConfigMapper.updateStatus(id, status);
        return 1;
    }
}
