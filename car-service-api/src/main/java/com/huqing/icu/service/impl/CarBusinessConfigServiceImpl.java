package com.huqing.icu.service.impl;

import com.huqing.common.base.PagingDto;
import com.huqing.common.utils.PageUtils;
import com.huqing.icu.mapper.CarBusinessConfigMapper;
import com.huqing.icu.model.dto.CarBusinessConfigQueryDto;
import com.huqing.icu.model.entity.CarBusinessConfig;
import com.huqing.icu.service.ICarBusinessConfigService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * @Description 车辆业务通用配置实现类
 * @Author huqing
 * @Date 2026/6/20 15:24
 **/
@Service
public class CarBusinessConfigServiceImpl implements ICarBusinessConfigService {

    @Resource
    private CarBusinessConfigMapper carBusinessConfigMapper;

    /**
     * 查询列表
     *
     * @param configType
     * @return
     */
    @Override
    public PagingDto<CarBusinessConfig> queryList(String configType) {
        CarBusinessConfigQueryDto queryDto = new CarBusinessConfigQueryDto();
        Integer startIndex = PageUtils.getPageStartIndex(queryDto.getCurrentPage(), queryDto.getPageSize());
        queryDto.setStartIndex(startIndex);
        queryDto.setConfigType(configType);

        Integer count = carBusinessConfigMapper.getNumByCondition(queryDto);
        if (count == 0) {
            return new PagingDto<>(Collections.emptyList(), 0, 0);
        }
        List<CarBusinessConfig> configList = carBusinessConfigMapper.selectByCondition(queryDto);
        return new PagingDto<>(configList, PageUtils.getTotalPage(count, queryDto.getPageSize()), count);
    }
}
