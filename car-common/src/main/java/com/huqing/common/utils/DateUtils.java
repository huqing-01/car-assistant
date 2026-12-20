package com.huqing.common.utils;

import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.exceptions.BusinessException;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * @Description 日期工具类
 * @Author huqing
 * @Date 2025/4/29 17:28
 **/
public final class DateUtils {

    private static final Logger logger = LoggerFactory.getLogger(DateUtils.class);

    public static final String yyyyMMDD = "yyyyMMdd";
    public static final String yyyyMMDDWithBar = "yyyy-MM-dd";
    public static final String yyyyMMDDWithBar2 = "yyyy/MM/dd";
    public static final String yyyyMMdd_HHmmss = "yyyy-MM-dd HH:mm:ss";
    public static final String yyyyMMdd_HHmm = "yyyyMMddHHmm";
    public static final String yyyyMMdd_HHmmBar = "yyyy-MM-dd HH:mm";

    public static String dateToStr(Date date, String format) {
        SimpleDateFormat df = new SimpleDateFormat(format);
        return df.format(date);
    }

    /**
     * 字符串转日期
     *
     * @param dateStr
     * @param format
     * @return
     * @throws ParseException
     */
    public static Date strToDate(String dateStr, String format) throws ParseException {
        return new SimpleDateFormat(format).parse(dateStr);
    }

    /**
     * 根据日期格式对日期转换字符串
     *
     * @param format
     * @param date
     * @return
     */
    public static String getFormatStringFromDate(String format, Date date) {
        return new SimpleDateFormat(format).format(date);
    }

    /**
     * 获取本年第一天0点的时间
     *
     * @param format
     * @return
     */
    public static String getTimesYearMorning(String format) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.MONTH, 0);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.MILLISECOND, 0);
        return dateToStr(cal.getTime(), format);
    }

    /**
     * 获取上一年0点的时间
     *
     * @param format
     * @return
     */
    public static String getTimesLastYearMorning(String format) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.MONTH, 0);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.YEAR, -1);
        return dateToStr(cal.getTime(), format);
    }

    /**
     * 获取本年最后一天的时间
     *
     * @param format
     * @return
     */
    public static String getTimesYearNight(String format) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.MONTH, 0);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), 1, 0, 0, 0);
        cal.add(Calendar.YEAR, 1);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.MILLISECOND, -1);
        return dateToStr(cal.getTime(), format);
    }

    /**
     * 获取上一年最后一天时间
     *
     * @param format
     * @return
     */
    public static String getTimesLastYearNight(String format) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.MONTH, 0);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.MILLISECOND, -1);
        return dateToStr(cal.getTime(), format);
    }

    /**
     * 获取本月第一天0点的时间
     *
     * @return
     */
    public static String getTimesMonthMorning(String format) {
        Calendar cal = Calendar.getInstance();
        cal.set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH), 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMinimum(Calendar.DAY_OF_MONTH));
        return dateToStr(cal.getTime(), format);
    }

    /**
     * 获取本月最后一天24点的时间
     *
     * @param format
     * @return
     */
    public static String getTimesMonthNight(String format) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, 1);
        cal.set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.MILLISECOND, -1);
        return dateToStr(cal.getTime(), format);
    }

    /**
     * 获取上个月第一天0点的时间
     *
     * @param format
     * @return
     */
    public static String getTimesLastMonthMorning(String format) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.add(Calendar.MONTH, -1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return dateToStr(cal.getTime(), format);
    }

    /**
     * 获取上个月最后一天24点的时间
     *
     * @param format
     * @return
     */
    public static String getTimesLastMonthNight(String format) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.MILLISECOND, -1);
        return dateToStr(cal.getTime(), format);
    }

    /**
     * 获取本周第一天0点时间
     *
     * @return
     */
    public static String getTimesWeeklyMorning(String format) {
        Calendar cal = Calendar.getInstance(Locale.CHINA);
        cal.setFirstDayOfWeek(Calendar.MONDAY); //以周一为首日
        cal.setTime(new Date());
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY); //周一
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return dateToStr(cal.getTime(), format);
    }

    /**
     * 获取本周最后一天
     *
     * @param format
     * @return
     */
    public static String getTimesWeeklyNight(String format) {
        Calendar cal = Calendar.getInstance(Locale.CHINA);
        cal.setFirstDayOfWeek(Calendar.MONDAY); //以周一为首日
        cal.setTime(new Date());
        cal.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY); //周一
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return dateToStr(cal.getTime(), format);
    }


    /**
     * 获取当前时间一定天数后的日期
     *
     * @param dateStr
     * @param days
     * @param format
     * @return
     * @throws ParseException
     */
    public static String getDateByDays(String dateStr, int days, String format) {
        try {
            Date date = DateUtils.strToDate(dateStr, format);
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            int day = cal.get(Calendar.DATE) + days;
            cal.set(Calendar.DATE, day);
            return DateUtils.getFormatStringFromDate(format, cal.getTime());
        } catch (ParseException e) {
            logger.error(e.toString());
            return null;
        }
    }

    public static String timestampToStr(Timestamp time, String format) {
        return new SimpleDateFormat(format).format(time);
    }

    /**
     * 获取当前日期
     *
     * @return
     */
    public static String getCurYyyyMMdd() {
        return DateFormatUtils.format(System.currentTimeMillis(), yyyyMMDDWithBar);
    }

    /**
     * 获取当前日期
     *
     * @return
     */
    public static String getCurYyyyMMddV2() {
        return DateFormatUtils.format(System.currentTimeMillis(), yyyyMMDD);
    }

    /**
     * LocalDate 转为 字符串
     *
     * @param localDate
     * @param format
     * @return
     */
    public static String localDateToStr(LocalDate localDate, String format) {
        return localDate.format(DateTimeFormatter.ofPattern(format));
    }

    /**
     * 校验字符串是否为真实存在的日期（yyyy-MM-dd），如 2026-02-30 视为不合法
     * 空白字符串视为通过（便于选填字段直接调用）；格式错误或日期不存在时抛出参数不合法异常
     *
     * @param dateStr  待校验日期字符串
     * @param errorMsg 校验失败提示信息（为空时使用默认提示）
     */
    public static void validateYyyyMMdd(String dateStr, String errorMsg) {
        if (StringUtils.isBlank(dateStr)) {
            return;
        }
        try {
            LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            throw new BusinessException(BusinessResponseCodeEnum.PARAMETER_INVALID.getCode(), StringUtils.defaultIfBlank(errorMsg, "日期格式不正确，应为YYYY-MM-DD"));
        }
    }

    /**
     * 校验字符串是否为真实存在的日期（yyyy-MM-dd），失败时使用默认提示
     *
     * @param dateStr 待校验日期字符串
     */
    public static void validateYyyyMMdd(String dateStr) {
        validateYyyyMMdd(dateStr, null);
    }

}
