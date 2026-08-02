package com.huqing.icu.service.impl;

import com.huqing.common.base.PagingDto;
import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.enums.OpenStatusEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.CopyUtils;
import com.huqing.common.utils.PageUtils;
import com.huqing.icu.mapper.CarVersionColorConfigMapper;
import com.huqing.icu.mapper.CarVersionConfigMapper;
import com.huqing.icu.mapper.UserCarMapper;
import com.huqing.icu.model.entity.CarVersionColorConfig;
import com.huqing.icu.model.entity.CarVersionConfig;
import com.huqing.icu.model.req.CarVersionColorConfigListQueryReq;
import com.huqing.icu.model.req.CarVersionColorConfigSaveReq;
import com.huqing.icu.service.ICarVersionColorConfigService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * @Description 汽车版本颜色配置 接口的实现类
 * @Author huqing
 * @Date 2026/6/30 22:46
 **/
@Service
public class CarVersionColorConfigServiceImpl implements ICarVersionColorConfigService {

    @Resource
    private CarVersionColorConfigMapper carVersionColorConfigMapper;
    @Resource
    private CarVersionConfigMapper carVersionConfigMapper;
    @Resource
    private UserCarMapper userCarMapper;

    /**
     * 新增或修改汽车版本颜色配置
     *
     * @param saveReq
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer save(CarVersionColorConfigSaveReq saveReq) {

        CarVersionColorConfig config = CopyUtils.copy(saveReq, CarVersionColorConfig.class);

        // 查看版本是否存在
        CarVersionConfig carVersionConfig = carVersionConfigMapper.selectById(saveReq.getVersionId());
        if (carVersionConfig == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_HAS_EXIST.getCode(), "版本不存在，请检查");
        }

        if (config.getId() == null) {
            carVersionColorConfigMapper.insert(config);
        } else {
            carVersionColorConfigMapper.updateById(config);
        }
        return 1;
    }

    /**
     * 删除版本颜色
     *
     * @param idList
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer delete(List<Long> idList) {
        // 先得查看有没有用户的汽车绑定了这个版本颜色，如果绑定了，则不能随便删
        for (Long id : idList) {
            CarVersionColorConfig config = carVersionColorConfigMapper.selectById(id);
            Integer num = userCarMapper.selectNumByColorId(id);
            if (num > 0) {
                throw new BusinessException(BusinessResponseCodeEnum.DATA_HAS_EXIST.getCode(), "已有 " + num + " 辆车关联了 " + config.getColorName() + " 不能删除");
            }
            carVersionColorConfigMapper.deleteById(id);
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
        CarVersionColorConfig config = carVersionColorConfigMapper.selectById(id);
        if (config == null) {
            throw new BusinessException(BusinessResponseCodeEnum.PARAMETER_INVALID.getCode(), "颜色不存在，请检查");
        }
        Integer newStatus = OpenStatusEnum.getOppositeCode(config.getStatus());
        carVersionColorConfigMapper.updateStatus(id, newStatus);
        return 1;
    }

    /**
     * 查询颜色列表
     *
     * @param queryReq
     * @return
     */
    @Override
    public PagingDto<CarVersionColorConfig> queryList(CarVersionColorConfigListQueryReq queryReq) {

        Integer startIndex = PageUtils.getPageStartIndex(queryReq.getPageIndex(), queryReq.getPageSize());
        Integer count = carVersionColorConfigMapper.getNumByCondition(queryReq.getVersionId(), queryReq.getColorName());
        if (count == 0) {
            return new PagingDto<>(Collections.emptyList(), 0, 0);
        }
        List<CarVersionColorConfig> configList = carVersionColorConfigMapper.selectByCondition(queryReq.getVersionId(), queryReq.getColorName(), startIndex, queryReq.getPageSize());
        return new PagingDto<>(configList, PageUtils.getTotalPage(count, queryReq.getPageSize()), count);
    }
}
