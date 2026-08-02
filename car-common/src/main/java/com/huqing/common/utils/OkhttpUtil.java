package com.huqing.common.utils;

import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @Description OkHttp的工具类
 * @Author huqing
 * @Date 2026/6/3 11:00
 **/
public class OkhttpUtil {

    private static final Logger logger = LoggerFactory.getLogger(OkhttpUtil.class);
    private static final MediaType JSON_MEDIA = MediaType.get("application/json; charset=utf-8");

    // 默认客户端，超时60秒
    private static final OkHttpClient okHttpClient = new OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build();

    // AI专用长超时客户端：10分钟
    private static final OkHttpClient aiOkHttpClient = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.MINUTES)
            .readTimeout(10, TimeUnit.MINUTES)
            .writeTimeout(10, TimeUnit.MINUTES)
            .build();

    /**
     * post 请求
     *
     * @param url     接口地址
     * @param params  参数
     * @param headers 请求头
     * @return
     */
    public static String post(String url, String params, Map<String, String> headers) {
        try {
            RequestBody body = RequestBody.create(params, JSON_MEDIA);
            Request.Builder builder = new Request.Builder().url(url).post(body);

            // 设置请求头
            if (headers != null && headers.size() > 0) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    builder.addHeader(entry.getKey(), entry.getValue());
                }
            }

            Request request = builder.build();
            try (Response response = okHttpClient.newCall(request).execute()) {
                ResponseBody respBody = response.body();
                return respBody != null ? respBody.string() : null;
            }
        } catch (Exception e) {
            logger.error("{} 接口请求失败", url, e);
            return null;
        }
    }

    /**
     * 专门调用 AI 的接口，因为 AI 的接口普遍需要几分钟才能返回数据
     *
     * @param url          接口地址
     * @param params       请求参数
     * @param headers      请求头
     * @param needLongTime 是否需要长时间，true-是 false-否
     * @return
     */
    public static String post(String url, String params, Map<String, String> headers, Boolean needLongTime) {
        try {
            RequestBody body = RequestBody.create(params, JSON_MEDIA);
            Request.Builder builder = new Request.Builder().url(url).post(body);

            // 设置请求头
            if (headers != null && headers.size() > 0) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    builder.addHeader(entry.getKey(), entry.getValue());
                }
            }

            Request request = builder.build();
            try (Response response = aiOkHttpClient.newCall(request).execute()) {
                ResponseBody respBody = response.body();
                return respBody != null ? respBody.string() : null;
            }
        } catch (Exception e) {
            logger.error("{} 接口请求失败", url, e);
            return null;
        }
    }

}
