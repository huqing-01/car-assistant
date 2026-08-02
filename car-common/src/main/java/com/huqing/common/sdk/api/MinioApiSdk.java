package com.huqing.common.sdk.api;

import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.exceptions.BusinessException;
import com.huqing.common.model.dto.SimpleMultipartFile;
import com.huqing.common.sdk.config.MinioConfig;
import io.minio.*;
import io.minio.errors.*;
import io.minio.http.Method;
import io.minio.messages.DeleteError;
import io.minio.messages.DeleteObject;
import io.minio.messages.Item;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.FastByteArrayOutputStream;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description minio接口调用
 * @Author huqing
 * @Date 2025/5/22 10:53
 **/
@Component
public class MinioApiSdk {

    private static final Logger logger = LoggerFactory.getLogger(MinioApiSdk.class);

    @Autowired
    private MinioConfig minioConfig;
    @Autowired
    private MinioClient minioClient;


    /**
     * 上传文件，返回文件url
     *
     * @Description
     * @Param bucketName
     * @Param prefix
     * @Param file
     * @Return java.lang.String
     **/
    public void upload(String bucket, String minioObjectName, MultipartFile file) {
        logger.info("begin upload file minioObjectName = {}, originalFilename = {}", minioObjectName, file.getOriginalFilename());
        String originalFilename = file.getOriginalFilename();
        if (StringUtils.isBlank(originalFilename)) {
            throw new RuntimeException();
        }

        try {
            PutObjectArgs objectArgs = PutObjectArgs.builder().bucket(bucket).object(minioObjectName)
                    .stream(file.getInputStream(), file.getSize(), -1).contentType(file.getContentType()).build();
            //上传文件，文件名称相同会覆盖
            minioClient.putObject(objectArgs);
            logger.info("upload file success, minioObjectName = {}, originalFilename = {}", minioObjectName, file.getOriginalFilename());
        } catch (Exception e) {
            logger.error("upload file fail, minioObjectName = {}, originalFilename = {}", minioObjectName, originalFilename, e);
            throw new BusinessException(BusinessResponseCodeEnum.FILE_UPLOAD_FAIL);
        }
    }


    /**
     * 文件下载
     */
    public void download(String bucket, String objectName, HttpServletResponse response) {
        InputStream inputStream;
        try {

            StatObjectArgs statObjectArgs = StatObjectArgs.builder().bucket(bucket).object(objectName).build();
            StatObjectResponse stat = minioClient.statObject(statObjectArgs);

            GetObjectArgs getObjectArgs = GetObjectArgs.builder().bucket(bucket).object(objectName).build();
            inputStream = minioClient.getObject(getObjectArgs);

            response.setContentType("application/force-download");
            response.setContentType(stat.contentType());
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(objectName, "UTF-8"));
            IOUtils.copy(inputStream, response.getOutputStream());
            inputStream.close();
        } catch (Exception e) {
            logger.error("download file error = {}", e.toString());
            throw new BusinessException(BusinessResponseCodeEnum.FILE_DOWNLOAD_FAIL);
        }
    }

    public void downloadV2(String bucket, String objectName, String fileName, HttpServletResponse response) {
           /* StatObjectArgs statObjectArgs = StatObjectArgs.builder().bucket(bucket).object(objectName).build();
            StatObjectResponse stat = minioClient.statObject(statObjectArgs);*/
        logger.info("begin download, fileName = {}, objectName = {}", fileName, objectName);
        GetObjectArgs getObjectArgs = GetObjectArgs.builder().bucket(bucket).object(objectName).build();
        ServletOutputStream outputStream = null;
        try {
            GetObjectResponse getObjectResponse = minioClient.getObject(getObjectArgs);
            byte[] buf = new byte[1024];
            int len;

            FastByteArrayOutputStream os = new FastByteArrayOutputStream();
            while ((len = getObjectResponse.read(buf)) != -1) {
                os.write(buf, 0, len);
            }
            os.flush();
            byte[] bytes = os.toByteArray();
            response.setCharacterEncoding("utf-8");
            //设置强制下载不打开
            //response.setContentType("application/force-download");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8"));
            outputStream = response.getOutputStream();
            outputStream.write(bytes);
            outputStream.flush();
        } catch (Exception e) {
            logger.error("download file objectName = {}, error = {}", objectName, e.toString());
            throw new BusinessException(BusinessResponseCodeEnum.FILE_DOWNLOAD_FAIL);
        } finally {
            try {
                outputStream.close();
            } catch (IOException e) {
                logger.error("outputStream close objectName = {}, error = {}", objectName, e.toString());
            }
        }
    }

    /**
     * 这个方法不能给前端用，因为这个下载方法，是将文件下载到服务器上，而不是下载到用户电脑上
     *
     * @param objectName
     * @param fileName
     * @param response
     */
    public void downloadV3(String bucket, String objectName, String fileName, HttpServletResponse response) {
        try {
            DownloadObjectArgs args = DownloadObjectArgs.builder().bucket(bucket).object(objectName).filename(fileName).overwrite(true).build();
            minioClient.downloadObject(args);
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("download file objectName = {}, error = {}", objectName, e.toString());
            throw new BusinessException(BusinessResponseCodeEnum.FILE_DOWNLOAD_FAIL);
        }
    }

    /**
     * 根据文件名，从minio中获取文件
     *
     * @param objectName
     * @return
     */
    public InputStream getObject(String bucket, String objectName) {
        InputStream inputStream;
        try {

            GetObjectArgs getObjectArgs = GetObjectArgs.builder().bucket(bucket).object(objectName).build();
            inputStream = minioClient.getObject(getObjectArgs);
            inputStream.close();
            return inputStream;
        } catch (Exception e) {
            logger.error("getObject file error = {}", e.toString());
            throw new BusinessException(BusinessResponseCodeEnum.FILE_DOWNLOAD_FAIL);
        }
    }

    public MultipartFile getObjectV2(String bucket, String objectName) {
        InputStream inputStream;
        try {

            StatObjectArgs statObjectArgs = StatObjectArgs.builder().bucket(bucket).object(objectName).build();
            StatObjectResponse statObjectResponse = minioClient.statObject(statObjectArgs);

            GetObjectArgs getObjectArgs = GetObjectArgs.builder().bucket(bucket).object(objectName).build();
            inputStream = minioClient.getObject(getObjectArgs);

            MultipartFile multipartFile = new SimpleMultipartFile(objectName, objectName, statObjectResponse.contentType(), inputStream);

            inputStream.close();
            return multipartFile;
        } catch (Exception e) {
            logger.error("getObject file error = {}", e.toString());
            throw new BusinessException(BusinessResponseCodeEnum.FILE_DOWNLOAD_FAIL);
        }
    }

    /**
     * 判断bucket是否存在，不存在则创建
     *
     * @Description
     * @Param bucketName bucket名称
     * @Return java.lang.Boolean
     **/
    public Boolean bucketExists(String bucket) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        boolean exists = false;
        exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            exists = true;
        }
        return exists;
    }


    /**
     * 列出存储桶中的所有对象
     *
     * @param bucket 存储桶名称
     * @return
     * @throws Exception
     */
    public Iterable<Result<Item>> listObjects(String bucket) {
        return minioClient.listObjects(ListObjectsArgs.builder().bucket(bucket).build());
    }

    /**
     * 列出存储桶中的所有对象名称
     *
     * @param bucketName 存储桶名称
     * @return
     * @throws Exception
     */
    public List<String> listObjectNames(String bucketName) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        List<String> listObjectNames = new ArrayList<>();
        Iterable<Result<Item>> myObjects = listObjects(bucketName);
        for (Result<Item> result : myObjects) {
            Item item = result.get();
            listObjectNames.add(item.objectName());
        }
        return listObjectNames;
    }


    /**
     * 删除文件
     *
     * @Description
     * @Param bucketName
     * @Param objectName
     * @Return boolean
     **/
    public boolean deleteFile(String bucket, String objectName) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(objectName).build());
        } catch (Exception e) {
            logger.error("delete file occur error, error = {}", e);
            throw new BusinessException(BusinessResponseCodeEnum.THIRD_API_REQUEST_ERROR);
        }
        return true;
    }

    /**
     * 批量删除
     *
     * @param objectNameList
     * @return
     */
    public boolean deleteFiles(String bucket, List<String> objectNameList) {
        logger.info("begin batch delete file, objectNameList = {}", objectNameList);
        List<DeleteObject> deleteObjects = objectNameList.stream().map(DeleteObject::new).collect(Collectors.toList());

        try {

            Integer failNum = 0;
            Iterable<Result<DeleteError>> results = minioClient.removeObjects(RemoveObjectsArgs.builder().bucket(bucket).objects(deleteObjects).build());

            //必须遍历迭代器才能删除成功
            for (Result<DeleteError> result : results) {
                failNum = failNum + 1;
                DeleteError deleteError = result.get();
                logger.error("batch delete file occur error, objectName = {}, error = {}, failNum = {}", deleteError.objectName(), deleteError.message(), failNum);
            }
            if (failNum.equals(0)) {
                logger.info("batch delete file success, objectNameList = {}", objectNameList);
            }
        } catch (Exception e) {
            logger.error("batch delete file fail, error = {}", e);

            //不要抛异常，不然导致mysql回滚了，minio无法回滚
        }
        return true;
    }

    /**
     * 文件重命名,做法是先复制旧文件，改文件名，相当于windows电脑上复制文件后重命名，最后删除源文件
     *
     * @param newFileName
     * @param oldFileName
     * @return
     */
    public Integer renameFile(String bucket, String newFileName, String oldFileName) {

        try {
            //复制源文件，然后改成新名称
            minioClient.copyObject(CopyObjectArgs.builder()
                    .bucket(bucket)
                    .object(newFileName)
                    .source(CopySource.builder().
                            bucket(bucket)
                            .object(oldFileName)
                            .build())
                    .build());
        } catch (Exception e) {
            logger.error("copy file occur error, newFileName = {}, oldFileName = {}, error = {}", newFileName, oldFileName, e);
            throw new BusinessException(BusinessResponseCodeEnum.THIRD_API_REQUEST_ERROR);
        }

        try {
            //删除源文件
            minioClient.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(oldFileName).build());
        } catch (Exception e) {
            logger.error("copy file fail, delete old file occur error, newFileName = {}, oldFileName = {}, error = {}", newFileName, oldFileName, e);

            //如果删除源文件失败，则需要把新文件删除，此时minio里依旧是源文件
            try {
                minioClient.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(newFileName).build());
            } catch (Exception ex) {
                logger.error("copy file fail, delete new file occur error, newFileName = {}, oldFileName = {}, error = {}", newFileName, oldFileName, ex);
                throw new BusinessException(BusinessResponseCodeEnum.THIRD_API_REQUEST_ERROR);
            }
            throw new BusinessException(BusinessResponseCodeEnum.THIRD_API_REQUEST_ERROR);
        }
        return 1;
    }

    /**
     * 文件访问路径
     *
     * @param objectName 存储桶里的对象名称
     * @return
     * @throws Exception
     */
    public String getObjectUrl(String bucket, String objectName) {
        String url = null;
        try {
            url = minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder().method(Method.GET).bucket(bucket).object(objectName).build());
        } catch (Exception e) {
            logger.error("get url from minio, error = {}", e.toString());
            throw new BusinessException(BusinessResponseCodeEnum.FILE_PREVIEW_FAIL);
        }
        return url;
    }

    /**
     * 判断文件是否存在
     *
     * @Description
     * @Param bucketName
     * @Param prefix
     * @Param fileName
     * @Return boolean
     **/
    public boolean isFileExists(String bucket, String objectName) {
        //false表示文件不存在，可以上传
        Boolean fileExists = false;
        StatObjectResponse response = null;
        try {
            response = minioClient.statObject(StatObjectArgs.builder().bucket(bucket).object(objectName).build());
            fileExists = true;
        } catch (ErrorResponseException e) {
            if (e.errorResponse() != null && "NoSuchKey".equals(e.errorResponse().code())) {
                fileExists = false;
                return fileExists;
            }

        } catch (Exception e) {
            logger.error("judget file exist occur error, error = ", e);
            throw new BusinessException(BusinessResponseCodeEnum.THIRD_API_REQUEST_ERROR);
        }
        return fileExists;
    }

    /**
     * 根据文件名获取文件
     *
     * @param fileName
     * @return
     */
    public StatObjectResponse statObject(String bucket, String fileName) {
        StatObjectResponse response = null;
        try {
            response = minioClient.statObject(StatObjectArgs.builder().bucket(bucket).object(fileName).build());
        } catch (Exception e) {
            logger.error("statObject error, error = {}", e);
            throw new BusinessException(BusinessResponseCodeEnum.THIRD_API_REQUEST_ERROR);
        }
        return response;
    }
}
