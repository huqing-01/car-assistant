package com.huqing.icu.service.impl;

import com.huqing.common.base.PagingDto;
import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.enums.DeleteStatusEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.utils.CopyUtils;
import com.huqing.common.utils.DateUtils;
import com.huqing.common.utils.PageUtils;
import com.huqing.icu.enums.CarChargeTypeEnum;
import com.huqing.icu.enums.CarExpenseTypeEnum;
import com.huqing.icu.enums.CarFuelTypeEnum;
import com.huqing.icu.mapper.CarExpenseRecordMapper;
import com.huqing.icu.mapper.UserCarInfoMapper;
import com.huqing.icu.model.dto.CarExpenseSummaryDto;
import com.huqing.icu.model.dto.CarExpenseTypeStatDto;
import com.huqing.icu.model.entity.CarExpenseRecord;
import com.huqing.icu.model.entity.UserCarInfo;
import com.huqing.icu.model.req.CarExpenseRecordIdReq;
import com.huqing.icu.model.req.CarExpenseRecordListQueryReq;
import com.huqing.icu.model.req.CarExpenseRecordSaveReq;
import com.huqing.icu.model.req.CarExpenseStatQueryReq;
import com.huqing.icu.model.vo.CarExpenseSummaryVo;
import com.huqing.icu.model.vo.CarExpenseTypeStatVo;
import com.huqing.icu.service.ICarExpenseRecordService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * @Description 汽车消费记录实现类
 * @Author huqing
 * @Date 2026/12/17 22:35
 **/
@Service
public class CarExpenseRecordServiceImpl implements ICarExpenseRecordService {

    /**
     * 消费记录列表每页固定条数
     */
    private static final int PAGE_SIZE = 20;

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
     * 新增或修改汽车消费记录
     *
     * @param userId  当前登录用户ID
     * @param saveReq
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer save(Long userId, CarExpenseRecordSaveReq saveReq) {
        // 非空、金额、长度等基础校验已由 CarExpenseRecordSaveReq 上的注解完成，这里只做 trim 与业务校验
        String date = StringUtils.trimToEmpty(saveReq.getDate());
        String type = StringUtils.trimToEmpty(saveReq.getType());
        String chargeType = StringUtils.trimToEmpty(saveReq.getChargeType());
        String fuelType = StringUtils.trimToEmpty(saveReq.getFuelType());
        String location = StringUtils.trimToEmpty(saveReq.getLocation());
        String remark = StringUtils.trimToEmpty(saveReq.getRemark());
        BigDecimal unitPrice = saveReq.getUnitPrice() == null ? BigDecimal.ZERO : saveReq.getUnitPrice();

        // 日期格式已由注解校验，这里补充校验日期真实存在（如 2026-02-30）
        DateUtils.validateYyyyMMdd(date, "消费日期格式不正确，应为YYYY-MM-DD");

        // 校验消费类型及其关联的充电/汽油类型是否为枚举中的合法值
        if (!isValidCode(CarExpenseTypeEnum.values(), CarExpenseTypeEnum::getCode, type)) {
            throw new BusinessException(BusinessResponseCodeEnum.PARAMETER_INVALID.getCode(), "消费类型不正确，请检查");
        }
        if (StringUtils.isNotBlank(chargeType)
                && !isValidCode(CarChargeTypeEnum.values(), CarChargeTypeEnum::getCode, chargeType)) {
            throw new BusinessException(BusinessResponseCodeEnum.PARAMETER_INVALID.getCode(), "充电类型不正确，请检查");
        }
        if (StringUtils.isNotBlank(fuelType)
                && !isValidCode(CarFuelTypeEnum.values(), CarFuelTypeEnum::getCode, fuelType)) {
            throw new BusinessException(BusinessResponseCodeEnum.PARAMETER_INVALID.getCode(), "汽油类型不正确，请检查");
        }

        // 消费类型与充电/汽油类型必须语义一致，避免脏字段导致统计/分类错乱
        validateTypeCombination(type, chargeType, fuelType);

        // 校验车辆是否存在且属于当前登录用户，防止越权挂账到他人车辆或不存在的车辆
        validateCarOwnership(saveReq.getCarId(), userId);

        // 统一从请求对象复制字段，再覆盖需要 trim 或默认值的字段
        CarExpenseRecord record = CopyUtils.copy(saveReq, CarExpenseRecord.class);
        record.setUserId(userId);
        record.setDate(date);
        record.setType(type);
        record.setChargeType(chargeType);
        record.setFuelType(fuelType);
        record.setUnitPrice(unitPrice);
        record.setLocation(location);
        record.setRemark(remark);

        Long excludeId = saveReq.getId();
        if (excludeId == null) {
            // 新增消费记录
            record.setIsDeleted(DeleteStatusEnum.NOT_DELETED.getCode());
            carExpenseRecordMapper.insert(record);
            return 1;
        }

        // 修改消费记录，只能修改自己的记录
        if (carExpenseRecordMapper.selectByIdAndUserId(excludeId, userId) == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "消费记录不存在，请检查");
        }
        // 置空后交给数据库的 ON UPDATE CURRENT_TIMESTAMP 自动刷新修改时间
        record.setUpdateTime(null);
        carExpenseRecordMapper.updateById(record);
        return 1;
    }

    /**
     * 分页查询消费记录列表，按id倒序，每页固定20条
     *
     * @param userId   当前登录用户ID
     * @param queryReq
     * @return
     */
    @Override
    public PagingDto<CarExpenseRecord> queryList(Long userId, CarExpenseRecordListQueryReq queryReq) {
        Integer count = carExpenseRecordMapper.selectNumByUserId(userId);
        if (count == null || count == 0) {
            return new PagingDto<>(Collections.emptyList(), 0, 0);
        }

        Integer startIndex = PageUtils.getPageStartIndex(queryReq.getPageIndex(), PAGE_SIZE);
        List<CarExpenseRecord> recordList = carExpenseRecordMapper.selectPageByUserId(userId, startIndex, PAGE_SIZE);
        return new PagingDto<>(recordList, PageUtils.getTotalPage(count, PAGE_SIZE), count);
    }

    /**
     * 删除消费记录，只能删除自己的记录
     *
     * @param userId 当前登录用户ID
     * @param idReq
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer delete(Long userId, CarExpenseRecordIdReq idReq) {
        CarExpenseRecord record = carExpenseRecordMapper.selectByIdAndUserId(idReq.getId(), userId);
        if (record == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "消费记录不存在，请检查");
        }
        carExpenseRecordMapper.deleteById(record.getId());
        return 1;
    }

    /**
     * 查询当前用户在指定时间范围、指定车辆下的消费总金额和总笔数
     *
     * @param userId   当前登录用户ID
     * @param queryReq
     * @return
     */
    @Override
    public CarExpenseSummaryVo querySummary(Long userId, CarExpenseStatQueryReq queryReq) {
        String[] dateRange = parseDateRange(queryReq.getTime());
        // 传了车辆过滤条件时，校验车辆属于当前用户，避免越权查询/静默返回0
        validateCarOwnershipIfPresent(queryReq.getCarId(), userId);
        CarExpenseSummaryDto summaryDto = carExpenseRecordMapper.selectSummary(
                userId, queryReq.getCarId(), dateRange[0], dateRange[1]);

        CarExpenseSummaryVo result = CopyUtils.copy(summaryDto, CarExpenseSummaryVo.class);
        if (result == null) {
            result = new CarExpenseSummaryVo();
        }
        result.setTotalAmount(result.getTotalAmount() == null ? BigDecimal.ZERO : result.getTotalAmount());
        result.setTotalCount(result.getTotalCount() == null ? 0 : result.getTotalCount());
        return result;
    }

    /**
     * 按消费类型统计金额、次数及金额占比
     *
     * @param userId   当前登录用户ID
     * @param queryReq
     * @return
     */
    @Override
    public List<CarExpenseTypeStatVo> queryTypeStat(Long userId, CarExpenseStatQueryReq queryReq) {
        String[] dateRange = parseDateRange(queryReq.getTime());
        // 传了车辆过滤条件时，校验车辆属于当前用户
        validateCarOwnershipIfPresent(queryReq.getCarId(), userId);
        List<CarExpenseTypeStatDto> statDtoList = carExpenseRecordMapper.selectTypeStat(
                userId, queryReq.getCarId(), dateRange[0], dateRange[1]);
        if (statDtoList == null || statDtoList.isEmpty()) {
            return Collections.emptyList();
        }

        // 计算所有类型总金额，用于计算占比
        BigDecimal allAmount = BigDecimal.ZERO;
        for (CarExpenseTypeStatDto dto : statDtoList) {
            if (dto.getTotalAmount() != null) {
                allAmount = allAmount.add(dto.getTotalAmount());
            }
        }

        List<CarExpenseTypeStatVo> resultList = new ArrayList<>(statDtoList.size());
        for (CarExpenseTypeStatDto dto : statDtoList) {
            CarExpenseTypeStatVo vo = CopyUtils.copy(dto, CarExpenseTypeStatVo.class);
            BigDecimal amount = dto.getTotalAmount() == null ? BigDecimal.ZERO : dto.getTotalAmount();
            vo.setTypeName(getExpenseTypeName(dto.getType()));
            vo.setTotalAmount(amount);
            vo.setTotalCount(vo.getTotalCount() == null ? 0 : vo.getTotalCount());
            // 占比保留2位小数，总金额为0时占比为0.00
            BigDecimal percent = allAmount.compareTo(BigDecimal.ZERO) == 0
                    ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                    : amount.multiply(BigDecimal.valueOf(100)).divide(allAmount, 2, RoundingMode.HALF_UP);
            vo.setPercent(percent);
            resultList.add(vo);
        }
        return resultList;
    }

    /**
     * 解析时间参数为日期查询区间 [startDate, endDate)，不传返回 [null, null]
     * 支持年份（2026）和年月（2026-12）
     *
     * @param time
     * @return
     */
    private String[] parseDateRange(String time) {
        String[] range = new String[]{null, null};
        if (StringUtils.isBlank(time)) {
            return range;
        }
        time = time.trim();
        try {
            if (time.matches("^\\d{4}$")) {
                int year = Integer.parseInt(time);
                range[0] = year + "-01-01";
                range[1] = (year + 1) + "-01-01";
            } else if (time.matches("^\\d{4}-\\d{2}$")) {
                YearMonth yearMonth = YearMonth.parse(time);
                range[0] = yearMonth.atDay(1).toString();
                range[1] = yearMonth.plusMonths(1).atDay(1).toString();
            } else {
                throw new BusinessException(BusinessResponseCodeEnum.PARAMETER_INVALID.getCode(), "时间格式不正确，应为YYYY或YYYY-MM");
            }
        } catch (DateTimeParseException e) {
            throw new BusinessException(BusinessResponseCodeEnum.PARAMETER_INVALID.getCode(), "时间格式不正确，应为YYYY或YYYY-MM");
        }
        return range;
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

    /**
     * 校验车辆存在且属于当前登录用户
     *
     * @param carId  车辆ID
     * @param userId 当前登录用户ID
     */
    private void validateCarOwnership(Long carId, Long userId) {
        if (carId == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "车辆不存在，请检查");
        }
        UserCarInfo car = userCarInfoMapper.selectByIdAndUserId(carId, userId);
        if (car == null) {
            throw new BusinessException(BusinessResponseCodeEnum.DATA_NOT_EXIST.getCode(), "车辆不存在，请检查");
        }
    }

    /**
     * 传了 carId 时校验车辆存在且属于当前登录用户，不传则不校验
     *
     * @param carId  车辆ID，可为空
     * @param userId 当前登录用户ID
     */
    private void validateCarOwnershipIfPresent(Long carId, Long userId) {
        if (carId == null) {
            return;
        }
        validateCarOwnership(carId, userId);
    }

    /**
     * 判断编码是否为指定枚举中的合法 code
     *
     * @param values     枚举常量数组
     * @param codeGetter 枚举 code 取值方法
     * @param code       待校验编码
     * @return
     */
    private <E extends Enum<E>> boolean isValidCode(E[] values, Function<E, String> codeGetter, String code) {
        return Arrays.stream(values).map(codeGetter).anyMatch(item -> item.equals(code));
    }

    /**
     * 根据消费类型code获取名称
     *
     * @param type
     * @return
     */
    private String getExpenseTypeName(String type) {
        return Arrays.stream(CarExpenseTypeEnum.values())
                .filter(item -> item.getCode().equals(type))
                .map(CarExpenseTypeEnum::getMsg)
                .findFirst()
                .orElse(type);
    }
}
