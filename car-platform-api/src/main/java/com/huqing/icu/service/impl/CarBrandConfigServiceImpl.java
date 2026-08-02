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
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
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
        Long parentId = saveReq.getParentId();

        // 如果父id不为空
        if (parentId != null && parentId != 0) {
            if (saveReq.getId() != null && parentId.equals(saveReq.getId())) {
                throw new BusinessException(BusinessResponseCodeEnum.PARAMETER_INVALID.getCode(), "父级品牌不能选择自己");
            }
            CarBrandConfig parentBrandConfig = carBrandConfigMapper.selectById(parentId);
            if (parentBrandConfig == null) {
                throw new BusinessException(BusinessResponseCodeEnum.PARAMETER_INVALID.getCode(), "父级品牌不存在，请检查");
            }
        }

        if (carBrandConfig.getId() == null) {
            carBrandConfig.setCreateBy(saveReq.getUserId());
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
        List<Long> deleteIdList = new ArrayList<>();
        for (Long id : idList) {
            CarBrandConfig carBrandConfig = carBrandConfigMapper.selectById(id);
            if (carBrandConfig == null) {
                throw new BusinessException(BusinessResponseCodeEnum.PARAMETER_INVALID.getCode(), "品牌不存在，请检查");
            }
            deleteIdList.add(id);

            // 如果父id不为0，则说明它是父品牌，需要查询有哪些子品牌
            if (0 != carBrandConfig.getParentId()) {
                List<Long> childIdList = carBrandConfigMapper.selectChildIdsByParentId(id);
                if (CollectionUtils.isNotEmpty(childIdList)) {
                    deleteIdList.addAll(carBrandConfigMapper.selectChildIdsByParentId(id));
                }
            }
        }

        Integer num = userCarMapper.selectNumByBrandIds(deleteIdList);
        if (num > 0) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_HAS_EXIST.getCode(), "已有 " + num + " 辆车关联了该品牌或子品牌，不能删除");
        }

        carBrandConfigMapper.deleteBatchIds(deleteIdList);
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
        if (carBrandConfig == null) {
            throw new BusinessException(BusinessResponseCodeEnum.PARAMETER_INVALID.getCode(), "品牌不存在，请检查");
        }
        Integer newStatus = OpenStatusEnum.getOppositeCode(carBrandConfig.getStatus());
        carBrandConfigMapper.updateStatus(id, newStatus);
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

        Integer startIndex = PageUtils.getPageStartIndex(queryReq.getPageIndex(), queryReq.getPageSize());
        Integer count = carBrandConfigMapper.getNumByCondition(queryReq.getBrandName(), queryReq.getParentId());
        if (count == 0) {
            return new PagingDto<>(Collections.emptyList(), 0, 0);
        }
        List<CarBrandConfig> configList = carBrandConfigMapper.selectByCondition(queryReq.getBrandName(), queryReq.getParentId(), startIndex, queryReq.getPageSize());
        return new PagingDto<>(configList, PageUtils.getTotalPage(count, queryReq.getPageSize()), count);
    }
}
