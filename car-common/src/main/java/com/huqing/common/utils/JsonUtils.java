package com.huqing.common.utils;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;
import com.huqing.common.exceptions.UnexpectedException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class JsonUtils {

    private static final Logger logger = LoggerFactory.getLogger(JsonUtils.class);

    public static String obj2String(Object object) {
        if (object != null) {
            // 不输出 fastjson 的 @type 等类型元信息，保证响应体是干净的标准 JSON
            return JSON.toJSONString(object);
        }
        return null;
    }

    public static <T> T getClazz(String text, Class<T> clazz) {
        if (StringUtils.isBlank(text)) {
            return null;
        }
        try {
            T t = JSON.parseObject(text, clazz);
            return t;
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new UnexpectedException("json格式转换错误");
        }
    }

    public static <T> List<T> getList(String text, Class<T> clazz) {
        if (StringUtils.isBlank(text)) {
            return null;
        }
        return JSON.parseArray(text, clazz);
    }


    public static JSONObject getJSONObject(String text) {
        if (StringUtils.isBlank(text)) {
            return null;
        }
        return JSON.parseObject(text);
    }

    public static String obj2StringForNull(Object object) {
        if (object != null) {
            //对象为null的字段也输出
            return JSON.toJSONString(object, JSONWriter.Feature.WriteMapNullValue);
        }
        return null;
    }
}
