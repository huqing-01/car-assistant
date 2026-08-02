package com.huqing.common.sdk.config;

import io.minio.MinioClient;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Description minio配置类
 * @Author huqing
 * @Date 2025/5/22 10:47
 **/
@Configuration
@Data
public class MinioConfig {

    @Value("${sdk.minio.access-key:}")
    private String accessKey;

    @Value("${sdk.minio.secret-key:}")
    private String secretKey;

    @Value("${sdk.minio.url:}")
    private String url;

    //知识库文件所在的桶
    @Value("${sdk.minio.know-bucket-name:}")
    private String knowBucketName;

    //公共桶
    @Value("${sdk.minio.common-bucket-name:}")
    private String commonBucketName;

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(url)
                .credentials(accessKey, secretKey)
                .build();
    }
}
