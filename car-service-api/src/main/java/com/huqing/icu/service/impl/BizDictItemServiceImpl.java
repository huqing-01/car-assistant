package com.huqing.icu.service.impl;

import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.icu.mapper.BizDictItemMapper;
import com.huqing.icu.mapper.BizDictMapper;
import com.huqing.icu.model.entity.BizDict;
import com.huqing.icu.model.entity.BizDictItem;
import com.huqing.icu.service.IBizDictItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description 字典项的实现类
 * @Author huqing
 * @Date 2026/9/13 18:13
 **/
@Service
public class BizDictItemServiceImpl implements IBizDictItemService {

    @Autowired
    private BizDictMapper bizDictMapper;
    @Autowired
    private BizDictItemMapper bizDictItemMapper;


    /**
     * 根据字典编码查询字典项
     *
     * @param dictCode
     * @return
     */
    @Override
    public List<BizDictItem> queryByDictCode(String dictCode) {
        BizDict bizDict = bizDictMapper.selectByDictCode(dictCode);
        if (bizDict == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "字典不存在，请检查");
        }

        List<BizDictItem> bizDictItemList = bizDictItemMapper.selectByDictCode(dictCode);
        return bizDictItemList;
    }
}
