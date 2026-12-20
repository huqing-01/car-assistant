package com.huqing.icu.service.impl;

import com.huqing.common.base.PagingDto;
import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.enums.IsOrNotEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.CopyUtils;
import com.huqing.common.utils.DateUtils;
import com.huqing.common.utils.PageUtils;
import com.huqing.icu.mapper.CarExpenseRecordMapper;
import com.huqing.icu.mapper.UserCarInfoMapper;
import com.huqing.icu.model.entity.UserCarInfo;
import com.huqing.icu.model.req.UserCarInfoListQueryReq;
import com.huqing.icu.model.req.UserCarInfoSaveReq;
import com.huqing.icu.model.vo.UserCarInfoDefaultVo;
import com.huqing.icu.service.IUserCarInfoService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * @Description 用户车辆信息实现类
 * @Author huqing
 * @Date 2026/12/17 21:55
 **/
@Service
public class UserCarInfoServiceImpl implements IUserCarInfoService {

    @Resource
    private UserCarInfoMapper userCarInfoMapper;

    @Resource
    private CarExpenseRecordMapper carExpenseRecordMapper;

    /**
     * 新增或修改指定用户的车辆
     *
     * @param saveReq 车辆保存请求，userId 由控制层从登录态写入
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer save(UserCarInfoSaveReq saveReq) {

        // 购车日期选填；格式已由注解校验，这里补充校验日期真实存在（如 2 月 30 日）
        DateUtils.validateYyyyMMdd(saveReq.getConsumeDate(), "购车日期格式不正确，应为YYYY-MM-DD");

        // 同一个用户下车辆名称不能重复（修改时排除自身）
        UserCarInfo oldCar = userCarInfoMapper.selectByUserIdAndName(saveReq.getUserId(), saveReq.getName(), saveReq.getId());
        if (oldCar != null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_HAS_EXIST.getCode(), "车辆名称已存在，请检查");
        }

        // 同一个用户下已填写的车牌号不能重复（修改时排除自身）
        if (StringUtils.isNotBlank(saveReq.getLicensePlateNumber())) {
            oldCar = userCarInfoMapper.selectByUserIdAndLicensePlateNumber(saveReq.getUserId(), saveReq.getLicensePlateNumber(), saveReq.getId());
            if (oldCar != null) {
                throw new BusinessException(BusinessResponseCodeEnum.DATA_HAS_EXIST.getCode(), "车牌号已存在，请检查");
            }
        }

        // 统一从请求对象复制字段，再覆盖需要 trim 或由后端决定的字段
        UserCarInfo userCarInfo = CopyUtils.copy(saveReq, UserCarInfo.class);

        // 不管是新增还是修改，只要把车辆设置成默认了，都需要取消该用户之前的默认车辆
        if (IsOrNotEnum.IS.getCode().equals(saveReq.getIsDefault())) {
            userCarInfoMapper.clearDefaultByUserId(saveReq.getUserId());
        }

        if (saveReq.getId() == null) {
            userCarInfoMapper.insert(userCarInfo);
        } else {
            // 修改车辆，只能修改自己的车辆
            oldCar = userCarInfoMapper.selectByIdAndUserId(saveReq.getId(), saveReq.getUserId());
            if (oldCar == null) {
                throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "车辆不存在，请检查");
            }
            userCarInfoMapper.updateById(userCarInfo);
        }
        return 1;
    }

    /**
     * 分页查询用户车辆列表，按id倒序（新添加的车辆优先展示），每页固定20条
     *
     * @param queryReq 车辆列表查询请求，userId 由控制层从登录态写入
     * @return
     */
    @Override
    public PagingDto<UserCarInfo> queryList(UserCarInfoListQueryReq queryReq) {
        Long userId = queryReq.getUserId();
        Integer count = userCarInfoMapper.selectNumByUserId(userId);
        if (count == 0) {
            return new PagingDto<>(Collections.emptyList(), 0, 0);
        }

        Integer startIndex = PageUtils.getPageStartIndex(queryReq.getPageIndex(), queryReq.getPageSize());
        List<UserCarInfo> userCarInfoList = userCarInfoMapper.selectPageByUserId(userId, startIndex, queryReq.getPageSize());
        return new PagingDto<>(userCarInfoList, PageUtils.getTotalPage(count, queryReq.getPageSize()), count);
    }

    /**
     * 删除车辆，只能删除自己的车辆
     *
     * @param id     车辆主键id
     * @param userId 当前登录用户ID
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer delete(Long id, Long userId) {
        UserCarInfo userCarInfo = userCarInfoMapper.selectByIdAndUserId(id, userId);
        if (userCarInfo == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "车辆不存在，请检查");
        }
        // 存在未删除的消费记录时禁止删除车辆，避免消费记录变成无归属车辆的孤儿数据
        Integer expenseCount = carExpenseRecordMapper.countByUserIdAndCarId(userId, id);
        if (expenseCount > 0) {
            throw new BusinessException(BusinessResponseCodeEnum.OPERATE_INVALID.getCode(), "该车辆下存在消费记录，请先删除相关消费记录后再删除车辆");
        }
        userCarInfoMapper.deleteById(id);
        return 1;
    }

    /**
     * 设置默认车辆，之前的默认车辆自动取消默认
     *
     * @param id     车辆主键id
     * @param userId 当前登录用户ID
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer setDefault(Long id, Long userId) {
        UserCarInfo userCarInfo = userCarInfoMapper.selectByIdAndUserId(id, userId);
        if (userCarInfo == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "车辆不存在，请检查");
        }

        // 已经是默认车辆则直接返回
        if (IsOrNotEnum.IS.getCode().equals(userCarInfo.getIsDefault())) {
            return 0;
        }

        // 先取消该用户其它车辆的默认状态，再将当前车辆设为默认
        userCarInfoMapper.clearDefaultByUserId(userId);
        userCarInfoMapper.updateIsDefault(id, IsOrNotEnum.IS.getCode());
        return 1;
    }

    /**
     * 查询用户的默认车辆信息，同时返回用户车辆总数
     *
     * @param userId 当前登录用户ID
     * @return
     */
    @Override
    public UserCarInfoDefaultVo queryDefault(Long userId) {
        UserCarInfo userCarInfo = userCarInfoMapper.selectDefaultByUserId(userId);
        Integer num = userCarInfoMapper.selectNumByUserId(userId);
        UserCarInfoDefaultVo result = new UserCarInfoDefaultVo();
        result.setDefaultCar(userCarInfo);
        result.setTotalCount(num);
        return result;
    }
}
