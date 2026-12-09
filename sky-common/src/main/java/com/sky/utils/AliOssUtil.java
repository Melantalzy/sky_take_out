package com.sky.utils;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.OSSException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import java.io.ByteArrayInputStream;


@Data
@AllArgsConstructor
@Slf4j
public class AliOssUtil {

    private String endpoint;
    private String accessKeyId;
    private String accessKeySecret;
    private String bucketName;

    /**
     * 文件上传
     *
     * @param bytes
     * @param objectName
     * @return
     */
    public String upload(byte[] bytes, String objectName) {
        OSS ossClient = createOssClient();

        try {
            // 创建PutObject请求。
            ossClient.putObject(bucketName, objectName, new ByteArrayInputStream(bytes));
        } catch (OSSException oe) {
            log.error("OSS服务拒绝文件上传，错误码：{}，请求ID：{}",
                    oe.getErrorCode(), oe.getRequestId(), oe);
            throw oe;
        } catch (ClientException ce) {
            log.error("连接OSS服务失败", ce);
            throw ce;
        } finally {
            ossClient.shutdown();
        }

        String endpointHost = endpoint
                .replaceFirst("^https?://", "")
                .replaceFirst("/+$", "");
        String filePath = "https://" + bucketName + "." + endpointHost + "/" + objectName;

        log.info("文件上传成功：{}", filePath);
        return filePath;
    }

    private OSS createOssClient() {
        // endpoint 未配置协议时，OSS SDK 会默认使用 HTTP（80 端口）。
        String ossEndpoint = endpoint.startsWith("http://") || endpoint.startsWith("https://")
                ? endpoint
                : "https://" + endpoint;

        return new OSSClientBuilder().build(ossEndpoint, accessKeyId, accessKeySecret);
    }
}
