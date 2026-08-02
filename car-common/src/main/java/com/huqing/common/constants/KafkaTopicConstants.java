package com.huqing.common.constants;

import org.springframework.context.annotation.Configuration;

/**
 * @Description kafka的topic名字，写在常量类里
 * @Author huqing
 * @Date 2025/6/3 15:32
 **/
@Configuration
public abstract class KafkaTopicConstants {

    //将上传的文件保存到向量数据库 -- 旧topic
    public static final String SAVE_FILE_TO_VECTOR_STORE = "save_file_to_vector_sore3";

    //将上传的文件保存到向量数据库 -- 新topic
    public static final String SAVE_FILE_TO_VECTOR_STORE_v2 = "save_file_to_vector_sore4";

    //从minio中删除文件  -- topic
    public static final String DELETE_FILE_FROM_MINIO = "delete_file_from_minio";

    //从es中删除文件的向量数据  -- topic
    public static final String DELETE_FILE_VECTOR_FROM_ES = "delete_file_vector_from_es";
}
