package com.huqing.icu.service.impl;

import com.huqing.common.base.PagingDto;
import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.CopyUtils;
import com.huqing.common.utils.DateUtils;
import com.huqing.common.utils.PageUtils;
import com.huqing.common.utils.ParamValidateUtils;
import com.huqing.icu.enums.CarChargeTypeEnum;
import com.huqing.icu.enums.CarExpenseTypeEnum;
import com.huqing.icu.enums.CarFuelTypeEnum;
import com.huqing.icu.mapper.CarExpenseRecordMapper;
import com.huqing.icu.mapper.UserCarInfoMapper;
import com.huqing.icu.model.dto.CarExpenseSummaryDto;
import com.huqing.icu.model.dto.CarExpenseTypeStatDto;
import com.huqing.icu.model.entity.CarExpenseRecord;
import com.huqing.icu.model.entity.UserCarInfo;
import com.huqing.icu.model.req.CarExpenseRecordListQueryReq;
import com.huqing.icu.model.req.CarExpenseRecordSaveReq;
import com.huqing.icu.model.req.CarExpenseStatQueryReq;
import com.huqing.icu.model.vo.CarExpenseSummaryResp;
import com.huqing.icu.model.vo.CarExpenseTypeStatResp;
import com.huqing.icu.service.ICarExpenseRecordService;
import jakarta.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @Description 汽车消费记录实现类
 * @Author huqing
 * @Date 2026/12/17 22:35
 **/
@Service
public class CarExpenseRecordServiceImpl implements ICarExpenseRecordService {

    /**
     * 充电消费类型编码
     */
    private static final String TYPE_CHARGE = "charge";

    /**
     * 加油消费类型编码
     */
    private static final String TYPE_FUEL = "fuel";

    @Resource
    private CarExpenseRecordMapper carExpenseRecordMapper;

    @Resource
    private UserCarInfoMapper userCarInfoMapper;

    /**
     * 新增或修改指定用户的汽车消费记录
     *
     * @param saveReq 消费记录保存请求，userId 由控制层从登录态写入
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer save(CarExpenseRecordSaveReq saveReq) {

        // 消费日期格式已由注解校验，这里补充校验日期真实存在（如 2026-02-30）
        DateUtils.validateYyyyMMdd(saveReq.getDate(), "消费日期格式不正确，应为YYYY-MM-DD");

        // 校验消费类型及关联的充电/汽油类型是否为枚举中的合法值
        CarExpenseTypeEnum carExpenseTypeEnum = CarExpenseTypeEnum.of(saveReq.getType());
        ParamValidateUtils.validateAvailable(carExpenseTypeEnum, "消费类型不正确，请检查");

        if (StringUtils.isNotBlank(saveReq.getChargeType())) {
            CarChargeTypeEnum carChargeTypeEnum = CarChargeTypeEnum.of(saveReq.getChargeType());
            ParamValidateUtils.validateAvailable(carChargeTypeEnum, "充电类型不正确，请检查");
        }

        if (StringUtils.isNotBlank(saveReq.getFuelType())) {
            CarFuelTypeEnum carFuelTypeEnum = CarFuelTypeEnum.of(saveReq.getFuelType());
            ParamValidateUtils.validateAvailable(carFuelTypeEnum, "汽油类型不正确，请检查");
        }

        // 消费类型与充电/汽油类型必须语义一致，避免脏字段导致统计/分类错乱
        validateTypeCombination(saveReq.getType(), saveReq.getChargeType(), saveReq.getFuelType());

        // 校验车辆存在且属于当前登录用户，防止越权挂账到他人车辆或不存在的车辆
        UserCarInfo car = userCarInfoMapper.selectByIdAndUserId(saveReq.getCarId(), saveReq.getUserId());
        if (car == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "车辆不存在，请检查");
        }

        // 统一从请求对象复制字段，再覆盖需要 trim 或默认值的字段
        CarExpenseRecord record = CopyUtils.copy(saveReq, CarExpenseRecord.class);

        if (saveReq.getId() == null) {
            carExpenseRecordMapper.insert(record);
        } else {
            carExpenseRecordMapper.updateById(record);
        }
        return 1;
    }

    /**
     * 分页查询用户消费记录列表，按id倒序，每页固定20条
     *
     * @param queryReq 消费记录列表查询请求，userId 由控制层从登录态写入
     * @return
     */
    @Override
    public PagingDto<CarExpenseRecord> queryList(CarExpenseRecordListQueryReq queryReq) {
        Long userId = queryReq.getUserId();
        Integer count = carExpenseRecordMapper.selectNumByUserId(userId);
        if (count == 0) {
            return new PagingDto<>(Collections.emptyList(), 0, 0);
        }

        Integer startIndex = PageUtils.getPageStartIndex(queryReq.getPageIndex(), queryReq.getPageSize());
        List<CarExpenseRecord> recordList = carExpenseRecordMapper.selectPageByUserId(userId, startIndex, queryReq.getPageSize());
        return new PagingDto<>(recordList, PageUtils.getTotalPage(count, queryReq.getPageSize()), count);
    }

    /**
     * 删除消费记录，只能删除自己的记录
     *
     * @param id     消费记录主键id
     * @param userId 当前登录用户ID
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer delete(Long id, Long userId) {
        CarExpenseRecord car = carExpenseRecordMapper.selectByIdAndUserId(id, userId);
        if (car == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "消费记录不存在，请检查");
        }
        carExpenseRecordMapper.deleteById(id);
        return 1;
    }

    /**
     * 查询当前用户在指定时间范围、指定车辆下的消费总金额和总笔数
     *
     * @param queryReq 统计查询请求，userId 由控制层从登录态写入
     * @return
     */
    @Override
    public CarExpenseSummaryResp querySummary(CarExpenseStatQueryReq queryReq) {

        if (queryReq.getCarId() != null) {
            CarExpenseRecord car = carExpenseRecordMapper.selectByIdAndUserId(queryReq.getCarId(), queryReq.getUserId());
            if (car == null) {
                throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "车辆不存在，请检查");
            }
        }

        // 查询指定时间范围内花了多少钱，记了多少笔
        CarExpenseSummaryDto summaryDto = carExpenseRecordMapper.selectSummary(queryReq.getUserId(), queryReq.getCarId(), queryReq.getQueryStartDate(), queryReq.getQueryEndDate());

        CarExpenseSummaryResp result = CopyUtils.copy(summaryDto, CarExpenseSummaryResp.class);
        if (result == null) {
            result = new CarExpenseSummaryResp();
        }
        return result;
    }

    /**
     * 按消费类型统计金额、次数及金额占比
     *
     * @param queryReq 统计查询请求，userId 由控制层从登录态写入
     * @return
     */
    @Override
    public List<CarExpenseTypeStatResp> queryTypeStat(CarExpenseStatQueryReq queryReq) {

        if (queryReq.getCarId() != null) {
            CarExpenseRecord car = carExpenseRecordMapper.selectByIdAndUserId(queryReq.getCarId(), queryReq.getUserId());
            if (car == null) {
                throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "车辆不存在，请检查");
            }
        }

        // 查询每种支出类型花了多少钱
        List<CarExpenseTypeStatDto> statDtoList = carExpenseRecordMapper.selectTypeStat(queryReq.getUserId(), queryReq.getCarId(), queryReq.getQueryStartDate(), queryReq.getQueryEndDate());
        if (CollectionUtils.isNotEmpty(statDtoList)) {
            return Collections.emptyList();
        }

        // 计算所有类型总金额，用于计算占比
        BigDecimal totalAmount = statDtoList.stream().map(o -> Optional.ofNullable(o.getTotalAmount()).orElse(BigDecimal.ZERO)).reduce(BigDecimal.ZERO, BigDecimal::add);

        List<CarExpenseTypeStatResp> respList = new ArrayList<>(statDtoList.size());
        for (CarExpenseTypeStatDto dto : statDtoList) {
            CarExpenseTypeStatResp resp = CopyUtils.copy(dto, CarExpenseTypeStatResp.class);
            resp.setTypeName(CarExpenseTypeEnum.getMsgByCode(dto.getType()));

            // 占比保留2位小数，总金额为0时占比为0.00
            BigDecimal percent = totalAmount.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : dto.getTotalAmount().divide(totalAmount, 2, BigDecimal.ROUND_HALF_UP);
            resp.setPercent(percent);
            respList.add(resp);
        }
        return respList;
    }


    /**
     * 校验消费类型与充电/汽油类型的组合约束：
     * charge 必须填 chargeType 且不能填 fuelType；fuel 必须填 fuelType 且不能填 chargeType；
     * 其它类型 chargeType、fuelType 都必须为空。
     *
     * @param type       消费类型
     * @param chargeType 充电类型
     * @param fuelType   汽油类型
     */
    private void validateTypeCombination(String type, String chargeType, String fuelType) {
        int paramInvalidCode = BusinessResponseCodeEnum.PARAMETER_INVALID.getCode();
        if (TYPE_CHARGE.equals(type)) {
            if (StringUtils.isBlank(chargeType)) {
                throw new BusinessException(paramInvalidCode, "充电记录必须选择充电类型");
            }
            if (StringUtils.isNotBlank(fuelType)) {
                throw new BusinessException(paramInvalidCode, "充电记录不能填写汽油类型");
            }
            return;
        }
        if (TYPE_FUEL.equals(type)) {
            if (StringUtils.isBlank(fuelType)) {
                throw new BusinessException(paramInvalidCode, "加油记录必须选择汽油类型");
            }
            if (StringUtils.isNotBlank(chargeType)) {
                throw new BusinessException(paramInvalidCode, "加油记录不能填写充电类型");
            }
            return;
        }
        if (StringUtils.isNotBlank(chargeType) || StringUtils.isNotBlank(fuelType)) {
            throw new BusinessException(paramInvalidCode, "该消费类型不能填写充电/汽油类型");
        }
    }
}
