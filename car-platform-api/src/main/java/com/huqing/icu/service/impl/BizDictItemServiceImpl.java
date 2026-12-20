package com.huqing.icu.service.impl;

import com.huqing.common.base.PagingDto;
import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.enums.OpenStatusEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.CopyUtils;
import com.huqing.common.utils.PageUtils;
import com.huqing.icu.mapper.BizDictItemMapper;
import com.huqing.icu.mapper.BizDictMapper;
import com.huqing.icu.model.entity.BizDict;
import com.huqing.icu.model.entity.BizDictItem;
import com.huqing.icu.model.req.BizDictItemListQueryReq;
import com.huqing.icu.model.req.BizDictItemSaveReq;
import com.huqing.icu.service.IBizDictItemService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * @Description 业务字典项的实现类
 * @Author huqing
 * @Date 2026/9/13 13:46
 **/
@Service
public class BizDictItemServiceImpl implements IBizDictItemService {

    @Resource
    private BizDictMapper bizDictMapper;
    @Resource
    private BizDictItemMapper bizDictItemMapper;

    /**
     * 新增或修改字典项
     *
     * @param saveReq
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer save(BizDictItemSaveReq saveReq) {

        // 查询字典编码是否存在
        BizDict bizDict = bizDictMapper.selectByDictCode(saveReq.getDictCode());
        if (bizDict == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_HAS_EXIST.getCode(), "字典不存在，请检查");
        }

        BizDictItem bizDictItem = CopyUtils.copy(saveReq, BizDictItem.class);
        if (bizDictItem.getId() == null) {

            // 如果是新增，则编码不能重复
            BizDictItem oldItem = bizDictItemMapper.selectByDictCodeAndItemCode(saveReq.getDictCode(), saveReq.getItemCode());
            if (oldItem != null) {
                throw new BusinessException(BusinessResponseCodeEnum.DATA_HAS_EXIST.getCode(), "字典编码已存在，不允许重复新增");
            }
            bizDictItemMapper.insert(bizDictItem);
        } else {
            bizDictItemMapper.updateById(bizDictItem);
        }
        return 1;
    }

    /**
     * 查询业务字典项列表
     *
     * @param queryReq
     * @return
     */
    @Override
    public PagingDto<BizDictItem> queryList(BizDictItemListQueryReq queryReq) {
        Integer startIndex = PageUtils.getPageStartIndex(queryReq.getPageIndex(), queryReq.getPageSize());
        Integer count = bizDictItemMapper.getNumByCondition(queryReq.getItemCode(), queryReq.getItemName());
        if (count == 0) {
            return new PagingDto<>(Collections.emptyList(), 0, 0);
        }
        List<BizDictItem> bizDictItemList = bizDictItemMapper.selectByCondition(queryReq.getItemCode(), queryReq.getItemName(), startIndex, queryReq.getPageSize());
        return new PagingDto<>(bizDictItemList, PageUtils.getTotalPage(count, queryReq.getPageSize()), count);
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
        BizDictItem bizDictItem = bizDictItemMapper.selectById(id);
        if (bizDictItem == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "字典项不存在，请检查");
        }
        Integer status = OpenStatusEnum.getOppositeCode(bizDictItem.getStatus());
        bizDictItem.setStatus(status);
        bizDictItemMapper.updateById(bizDictItem);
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
        bizDictItemMapper.deleteBatchIds(idList);
        return 1;
    }
}
