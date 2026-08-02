package com.huqing.common.utils;/*
package com.teligen.common.utils;

import com.alibaba.fastjson2.JSONObject;
import jakarta.annotation.PostConstruct;
import org.apache.http.Consts;
import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.ParseException;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.TrustStrategy;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

*/
/**
 * @Description http工具类
 * @Author huqing
 * @Date 2026/3/18 14:40
 **//*

@Component
public class HttpUtils {

    private static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;

    private static Logger logger = LoggerFactory.getLogger(HttpUtils.class);

    private CloseableHttpClient httpClient;

    static CloseableHttpResponse httpResponse;

    */
/**
 * 设置请求和传输超时时间
 *//*

    private final RequestConfig requestConfig = RequestConfig.custom().setSocketTimeout(10000).setConnectTimeout(10000).build();

    @PostConstruct
    public void init() {
        final SSLConnectionSocketFactory sslsf;
        try {
            sslsf = new SSLConnectionSocketFactory(SSLContext.getDefault(),
                    NoopHostnameVerifier.INSTANCE);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
        PoolingHttpClientConnectionManager cm = new PoolingHttpClientConnectionManager();
        // Increase max total connection to 200
        cm.setMaxTotal(200);
        httpClient = HttpClients.custom().setSSLSocketFactory(sslsf).setConnectionManager(cm).build();
    }

    */
/**
 * HTTP Get 获取内容
 *
 * @param url    请求的url地址 ?之前的地址
 * @param params 请求的参数
 * @return 页面内容
 *//*

    public String sendGet(String url, Map<String, Object> params) throws ParseException, IOException {

        if (params != null && !params.isEmpty()) {

            List<NameValuePair> pairs = new ArrayList<>(params.size());

            for (String key : params.keySet()) {
                pairs.add(new BasicNameValuePair(key, params.get(key).toString()));
            }
            url += "?" + EntityUtils.toString(new UrlEncodedFormEntity(pairs), DEFAULT_CHARSET);
        }

        HttpGet httpGet = new HttpGet(url);

        CloseableHttpResponse response = httpClient.execute(httpGet);
        int statusCode = response.getStatusLine().getStatusCode();
        if (statusCode != 200) {
            httpGet.abort();
            throw new RuntimeException("HttpClient,error status code :" + statusCode);
        }
        HttpEntity entity = response.getEntity();
        String result = null;
        if (entity != null) {
            result = EntityUtils.toString(entity, "utf-8");
            EntityUtils.consume(entity);
            response.close();
            return result;
        } else {
            return null;
        }
    }


    */
/**
 * HTTP Get 获取内容
 *
 * @param url       请求的url地址 ?之前的地址
 * @param params    请求的参数
 * @param headerMap header的参数
 * @return 页面内容
 *//*

    public String sendGet(String url, Map<String, Object> params, Map<String, String> headerMap) throws ParseException, IOException, URISyntaxException {

        URIBuilder uriBuilder = new URIBuilder(url);
        if (params != null && !params.isEmpty()) {
            List<NameValuePair> pairs = new ArrayList<>(params.size());
            for (String key : params.keySet()) {
                if (params.get(key) != null) {
                    Object o = params.get(key);
                    if (o instanceof List) {
                        List list = (List) o;
                        for (Object item : list) {
                            uriBuilder.addParameter(key, item.toString());
                        }
                    } else {
                        uriBuilder.addParameter(key, params.get(key).toString());
                    }
                }
            }
            url += "?" + EntityUtils.toString(new UrlEncodedFormEntity(pairs), DEFAULT_CHARSET);
        }

        HttpGet httpGet = new HttpGet(uriBuilder.build());

        if (headerMap != null && !headerMap.isEmpty()) {
            for (String key : headerMap.keySet()) {
                httpGet.addHeader(key, headerMap.get(key));
            }
        }

        //这行代码解决sdc接口证书的问题
        httpClient = this.createSSLClientDefault();

        CloseableHttpResponse response = httpClient.execute(httpGet);
        int statusCode = response.getStatusLine().getStatusCode();
        if (statusCode != 200) {
            httpGet.abort();
            throw new RuntimeException("HttpClient,error status code :" + statusCode);
        }
        HttpEntity entity = response.getEntity();
        String result = null;
        if (entity != null) {
            result = EntityUtils.toString(entity, "utf-8");
            EntityUtils.consume(entity);
            response.close();
            return result;
        } else {
            return null;
        }
    }

    */
/**
 * 请求方法
 *
 * @param url    地址
 * @param params 参数
 * @return 结果对象
 *//*

    public String post(String url, Map<String, String> params, Map<String, String> headers) {
        String responseStr = null;

        HttpPost request = new HttpPost(url);
        request.setConfig(requestConfig);

        if (headers != null && headers.size() > 0) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                request.addHeader(entry.getKey(), entry.getValue());
            }
        }
        List<NameValuePair> nvps = new ArrayList<>();
        if (params.size() > 0) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                nvps.add(new BasicNameValuePair(entry.getKey(), entry.getValue()));
            }
        }
        //转码  封装成请求实体
        HttpEntity reqEntity = new UrlEncodedFormEntity(nvps, Consts.UTF_8);
        request.setEntity(reqEntity);
        //解决中文乱码问题
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            responseStr = EntityUtils.toString(response.getEntity(), DEFAULT_CHARSET);
        } catch (IOException e) {
            logger.error(url + "接口请求失败", e);
        }

        return responseStr;
    }

    */
/**
 * 请求方法
 *
 * @param url    地址
 * @param params 参数
 * @return 结果对象
 *//*

    public JSONObject postMultiData(String url, Map<String, String> params) {
        JSONObject rawResponse = null;

        HttpPost request = new HttpPost(url);
        request.setConfig(requestConfig);

        List<NameValuePair> nvps = new ArrayList<>();
        if (params.size() > 0) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                nvps.add(new BasicNameValuePair(entry.getKey(), entry.getValue()));
            }
        }
        //转码  封装成请求实体
        HttpEntity reqEntity = new UrlEncodedFormEntity(nvps, Consts.UTF_8);
        request.setEntity(reqEntity);
        //解决中文乱码问题
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            String responseStr = EntityUtils.toString(response.getEntity(), DEFAULT_CHARSET);
            rawResponse = JSONObject.parseObject(responseStr);
        } catch (IOException e) {
            logger.error(url + "接口请求失败", e);
        }

        return rawResponse;
    }

    */
/**
 * 请求方法 前面有post方法，因为param是Map<String, String>类型，而我必须用String类型，为了不影响别人的代码，所以我重新写了一个方法
 *
 * @param url    地址
 * @param params 参数
 * @return 结果对象
 *//*

    public String postRequest(String url, String params, Map<String, String> headers) {
        String responseStr = null;

        HttpPost request = new HttpPost(url);
        RequestConfig config = RequestConfig.custom().setSocketTimeout(300000).setConnectTimeout(300000).build();
        request.setConfig(config);

        if (headers != null && headers.size() > 0) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                request.addHeader(entry.getKey(), entry.getValue());
            }
        }

        //转码  封装成请求实体
        StringEntity reqEntity = new StringEntity(params, ContentType.APPLICATION_JSON);
        request.setEntity(reqEntity);

        //这行代码解决sdc接口证书的问题
        httpClient = this.createSSLClientDefault();

        //解决中文乱码问题
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            responseStr = EntityUtils.toString(response.getEntity(), DEFAULT_CHARSET);
        } catch (IOException e) {
            logger.error(url + "接口请求失败", e);
        }

        return responseStr;
    }


    */
/**
 * 以下代码解决sdc接口证书的问题
 *
 * @return
 *//*

    public static CloseableHttpClient createSSLClientDefault() {
        try {
            SSLContext sslContext = new SSLContextBuilder().loadTrustMaterial(null, new TrustStrategy() {
                // 信任所有
                public boolean isTrusted(X509Certificate[] chain, String authType) throws CertificateException {
                    return true;
                }
            }).build();
            HostnameVerifier hostnameVerifier = NoopHostnameVerifier.INSTANCE;
            SSLConnectionSocketFactory sslsf = new SSLConnectionSocketFactory(sslContext, hostnameVerifier);
            return HttpClients.custom().setSSLSocketFactory(sslsf).build();
        } catch (KeyManagementException e) {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (KeyStoreException e) {
            e.printStackTrace();
        }
        return HttpClients.createDefault();


    }


    public String postRequestBody(String url, String body, Map<String, String> headers) {
        String responseStr = null;
        HttpPost request = new HttpPost(url);
        RequestConfig config = RequestConfig.custom().setSocketTimeout(30000).setConnectTimeout(30000).build();
        request.setConfig(config);
        if (headers != null && headers.size() > 0) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                request.addHeader(entry.getKey(), entry.getValue());
            }
        }
        // 设置请求体
        request.setEntity(new StringEntity(body, ContentType.APPLICATION_JSON));
        // 处理请求
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            responseStr = EntityUtils.toString(response.getEntity(), DEFAULT_CHARSET);
        } catch (IOException e) {
            logger.error(url + "接口请求失败", e);
        }
        return responseStr;
    }
}
*/
