package com.huqing.common.utils;

/**
 * @Description 定时任务工具类
 * @Author huqing
 * @Date 2026/3/25 15:32
 **/
public class CronUtils {

    /**
     * 生成每天执行的 cron，例如：每天10:08 -> 0 8 10 * * ?
     *
     * @param hour
     * @param minute
     * @return
     */
    public static String getDailyCron(Integer hour, Integer minute) {
        // 秒固定为0，分、时由参数决定，日、月为任意（*），周为不指定（？）
        return String.format("0 %d %d * * ?", minute, hour);
    }

    /**
     * 生成每周执行的 Cron，例如：每周二 10:08 -> 0 8 10 ? * 2
     *
     * @param weekDay
     * @param hour
     * @param minute
     * @return
     */
    public static String getWeeklyCron(Integer weekDay, Integer hour, Integer minute) {
        // 秒固定为0，分、时由参数决定，日为不指定（？），月为任意（*），周由参数决定
        return String.format("0 %d %d ? * %d", minute, hour, weekDay);
    }

}
