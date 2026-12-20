package com.huqing.icu.service.impl;

import com.huqing.common.base.PagingDto;
import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.enums.OpenStatusEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.CopyUtils;
import com.huqing.common.utils.PageUtils;
import com.huqing.icu.mapper.BizDictMapper;
import com.huqing.icu.model.entity.BizDict;
import com.huqing.icu.model.req.BizDictListQueryReq;
import com.huqing.icu.model.req.BizDictSaveReq;
import com.huqing.icu.service.IBizDictService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * @Description 业务字典的实现类
 * @Author huqing
 * @Date 2026/9/13 13:46
 **/
@Service
public class BizDictServiceImpl implements IBizDictService {

    @Resource
    private BizDictMapper bizDictMapper;

    /**
     * 新增或修改字典
     *
     * @param saveReq
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer save(BizDictSaveReq saveReq) {
        BizDict bizDict = CopyUtils.copy(saveReq, BizDict.class);
        if (bizDict.getId() == null) {

            // 如果是新增，则编码不能重复
            BizDict oldBizDict = bizDictMapper.selectByDictCode(saveReq.getDictCode());
            if (oldBizDict != null) {
                throw new BusinessException(BusinessResponseCodeEnum.DATA_HAS_EXIST.getCode(), "字典编码已存在，不允许重复新增");
            }
            bizDictMapper.insert(bizDict);
        } else {
            bizDictMapper.updateById(bizDict);
        }
        return 1;
    }

    /**
     * 查询业务字典列表
     *
     * @param queryReq
     * @return
     */
    @Override
    public PagingDto<BizDict> queryList(BizDictListQueryReq queryReq) {
        Integer startIndex = PageUtils.getPageStartIndex(queryReq.getPageIndex(), queryReq.getPageSize());
        Integer count = bizDictMapper.getNumByCondition(queryReq.getDictCode(), queryReq.getDictName());
        if (count == 0) {
            return new PagingDto<>(Collections.emptyList(), 0, 0);
        }
        List<BizDict> bizDictList = bizDictMapper.selectByCondition(queryReq.getDictCode(), queryReq.getDictName(), startIndex, queryReq.getPageSize());
        return new PagingDto<>(bizDictList, PageUtils.getTotalPage(count, queryReq.getPageSize()), count);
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
        BizDict bizDict = bizDictMapper.selectById(id);
        if (bizDict == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "字典不存在，请检查");
        }
        Integer status = OpenStatusEnum.getOppositeCode(bizDict.getStatus());
        bizDict.setStatus(status);
        bizDictMapper.updateById(bizDict);
        return 1;
    }

    /**
     * 删除
     *
     * @param idList
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer delete(List<Long> idList) {
        bizDictMapper.deleteBatchIds(idList);
        return 1;
    }
}
