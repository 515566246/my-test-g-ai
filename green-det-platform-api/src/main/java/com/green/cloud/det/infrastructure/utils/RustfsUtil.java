package com.green.cloud.det.infrastructure.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.green.cloud.det.enums.ProjectProcessTypeEnum;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Rustfs 对象存储工具类（基于 AWS S3 SDK）
 *
 * @author wuxy
 * @date 2026-04-24
 */
@Slf4j
@Component
public class RustfsUtil {

    @Value("${rustfs.server.url:https://rustfs.wh-ge.com}")
    private String serverUrl;

    @Value("${rustfs.access.key:49LxvgaO1PXHX6LeZ6r5}")
    private String accessKey;

    @Value("${rustfs.secret.key:3kxsVu3SdsvGMhxOBY2P0luW3WTQldhqzQrj6l1M}")
    private String secretKey;

    @Value("${rustfs.bucket.name:yunnan}")
    private String defaultBucket;

    @Value("${rustfs.bucket.public-name:yunnan-public}")
    private String publicBucket;

    @Value("${rustfs.token.expire:3600}")
    private Long tokenExpireSeconds;

    @Value("${ rustfs.region:cn-northwest-1}")
    private String region;

    private S3Client s3Client;
    private S3Presigner s3Presigner;

    public Map<String, Object> getDetNewFileByProjectId(String projectName, Integer type) {
        ProjectProcessTypeEnum projectProcessTypeEnum = ProjectProcessTypeEnum.getByCode(type);
        String dir = projectProcessTypeEnum.getDir();
        Map<String, Object> config = new HashMap<>();
        config.put("serverUrl", serverUrl);
        config.put("accessKey", accessKey);
        config.put("secretKey", secretKey);
        config.put("dir", String.format(dir, projectName));
        return config;
    }


    @PostConstruct
    public void init() {
        if (StrUtil.isBlank(serverUrl)) {
            log.warn("Rustfs server URL is not configured");
            return;
        }

        AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);

        this.s3Client = S3Client.builder()
                .endpointOverride(URI.create(serverUrl))
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .forcePathStyle(true) // 强制使用路径样式访问
                .build();

        this.s3Presigner = S3Presigner.builder()
                .endpointOverride(URI.create(serverUrl))
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(true) // 强制使用路径样式
                        .build())
                .build();

        log.info("RustfsUtil initialized, server: {}, bucket: {}", serverUrl, defaultBucket);
    }

    @PreDestroy
    public void destroy() {
        if (s3Client != null) {
            s3Client.close();
        }
        if (s3Presigner != null) {
            s3Presigner.close();
        }
    }

    // ======================== 内部类 ========================

    @Data
    public static class UploadResult {
        private boolean success;
        private String url;
        private String key;
        private Long size;
        private String mimeType;
        private String errorMsg;
    }

    @Data
    public static class TempCertificate {
        private String access;
        private String secret;
        private String securityToken;
        private Long expiresAt;
    }

    // ======================== ObjectKey 生成 ========================

    /**
     * 生成项目文件ObjectKey
     */
    public static String getProjectObjectKey(Long projectId, String namePrefix) {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String objectKey = "fd/user/{}/{}/{}.{}";
        return StrUtil.format(objectKey, projectId, dateStr, _getFileId(), namePrefix);
    }

    /**
     * 生成用户名文件ObjectKey
     */
    public static String geUserNameObjectKey(String userName, String namePrefix) {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String objectKey = "fd/user/{}/{}/{}.{}";
        return StrUtil.format(objectKey, userName, dateStr, _getFileId(), namePrefix);
    }

    private synchronized static String _getFileId() {
        return String.valueOf(IdUtil.getSnowflakeNextId());
    }

    // ======================== 上传 ========================

    /**
     * 上传文件到私有桶，上传后删除本地文件
     */
    public UploadResult upload(String objectKey, String localPath) {
        UploadResult result = uploadNotDel(objectKey, localPath);
        if (result.isSuccess()) {
            deleteFile(localPath);
        }
        return result;
    }

    /**
     * 上传文件到私有桶，不删除本地文件
     */
    public UploadResult uploadNotDel(String objectKey, String localPath) {
        UploadResult result = new UploadResult();
        result.setKey(objectKey);

        try {
            File file = new File(localPath);
            if (!file.exists()) {
                result.setSuccess(false);
                result.setErrorMsg("文件不存在: " + localPath);
                return result;
            }

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(defaultBucket)
                    .key(objectKey)
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromFile(file));

            result.setSuccess(true);
            result.setSize(file.length());
            result.setUrl(buildObjectUrl(defaultBucket, objectKey));
            result.setMimeType(Files.probeContentType(file.toPath()));

            log.info("[Rustfs]上传文件成功, bucket={}, key={}", defaultBucket, objectKey);
        } catch (Exception e) {
            log.error("[Rustfs]上传文件异常, bucket={}, key={}", defaultBucket, objectKey, e);
            result.setSuccess(false);
            result.setErrorMsg(e.getMessage());
        }
        return result;
    }

    /**
     * 上传文件到公有桶，上传后删除本地文件
     */
    public UploadResult uploadPublic(String objectKey, String localPath) {
        UploadResult result = uploadToPublicNotDel(objectKey, localPath);
        if (result.isSuccess()) {
            deleteFile(localPath);
        }
        return result;
    }

    /**
     * 上传文件到公有桶，不删除本地文件
     */
    public UploadResult uploadToPublicNotDel(String objectKey, String localPath) {
        UploadResult result = new UploadResult();
        result.setKey(objectKey);

        try {
            File file = new File(localPath);
            if (!file.exists()) {
                result.setSuccess(false);
                result.setErrorMsg("文件不存在: " + localPath);
                return result;
            }

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(publicBucket)
                    .key(objectKey)
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromFile(file));

            result.setSuccess(true);
            result.setSize(file.length());
            result.setUrl(buildPublicObjectUrl(objectKey));
            result.setMimeType(Files.probeContentType(file.toPath()));

            log.info("[Rustfs]上传文件到公有桶成功, bucket={}, key={}", publicBucket, objectKey);
        } catch (Exception e) {
            log.error("[Rustfs]上传文件到公有桶异常, bucket={}, key={}", publicBucket, objectKey, e);
            result.setSuccess(false);
            result.setErrorMsg(e.getMessage());
        }
        return result;
    }

    /**
     * 上传文件(流方式)到私有桶
     */
    public UploadResult uploadStream(String objectKey, InputStream inputStream, String contentType, long size) {
        UploadResult result = new UploadResult();
        result.setKey(objectKey);

        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(defaultBucket)
                    .key(objectKey).contentType(contentType).contentLength(size)
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(inputStream, size));

            result.setSuccess(true);
            result.setUrl(getTempUrl(defaultBucket, objectKey));

            log.info("[Rustfs]上传文件流成功, bucket={}, key={}", defaultBucket, objectKey);
        } catch (Exception e) {
            log.error("[Rustfs]上传文件流异常, bucket={}, key={}", defaultBucket, objectKey, e);
            result.setSuccess(false);
            result.setErrorMsg(e.getMessage());
        }
        return result;
    }


    // ======================== 下载 ========================

    /**
     * 下载文件到本地路径（私有桶）
     */
    public void downloadToFile(String objectKey, String localFilePath) {
        doDownloadToFile(defaultBucket, objectKey, localFilePath);
    }

    /**
     * 下载文件到本地路径（公有桶）
     */
    public void downloadPublicToFile(String objectKey, String localFilePath) {
        doDownloadToFile(publicBucket, objectKey, localFilePath);
    }


    // ======================== 临时链接 ========================

    /**
     * 获取临时访问链接（GET预签名URL）- 私有桶
     */
    public String getTempUrl(String objectKey) {
        return getTempUrl(defaultBucket, objectKey);
    }

    /**
     * 获取临时访问链接（指定桶）
     */
    public String getTempUrl(String bucket, String objectKey) {
        return doGetPresignedUrl(bucket, objectKey, tokenExpireSeconds);
    }

    // ======================== 拷贝 ========================

    /**
     * 拷贝文件：私有桶 → 公有桶
     */
    public String copyToPublic(String sourceObjectKey, String targetObjectKey) {
        return doCopyObject(defaultBucket, sourceObjectKey, publicBucket, targetObjectKey);
    }

    // ======================== 删除 ========================

    /**
     * 删除文件（私有桶）
     */
    public boolean delete(String objectKey) {
        return delete(defaultBucket, objectKey);
    }

    /**
     * 删除文件（指定桶）
     */
    public boolean delete(String bucket, String objectKey) {
        if (StrUtil.isBlank(bucket)) {
            bucket = defaultBucket;
        }
        try {
            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(bucket)
                    .key(objectKey)
                    .build();

            s3Client.deleteObject(deleteObjectRequest);
            log.info("[Rustfs]删除文件成功, bucket={}, key={}", bucket, objectKey);
            return true;
        } catch (Exception e) {
            log.error("[Rustfs]删除文件异常, bucket={}, key={}", bucket, objectKey, e);
            return false;
        }
    }

    // ======================== STS凭证 ========================

    /**
     * 获取临时安全凭证
     * 注意: AWS S3 SDK 不直接支持获取 STS 凭证，需要使用 AWS STS Client
     * 如果 Rustfs 服务支持 AssumeRole，可以在此实现
     */
    public TempCertificate getTempCertificate() {
        // S3 SDK 本身不提供获取临时凭证的功能
        // 如果需要，可以额外引入 aws-sts 依赖来实现
        log.warn("[Rustfs]getTempCertificate 需要额外配置 AWS STS，请使用持久化的 AccessKey/SecretKey");
        return null;
    }

    // ======================== 工具方法 ========================

    /**
     * 删除本地文件
     */
    public static void deleteFile(String filePath) {
        try {
            Files.deleteIfExists(Paths.get(filePath));
        } catch (Exception e) {
            log.error("[文件删除]异常, filePath={}", filePath, e);
        }
    }

    /**
     * 根据URL下载文件到本地
     */
    public void downloadFile(String downloadUrl, String localPath) {
        try {
            Path targetPath = Paths.get(localPath);
            Files.createDirectories(targetPath.getParent());

            java.net.URL url = new java.net.URL(downloadUrl);
            try (InputStream in = url.openStream()) {
                Files.copy(in, targetPath);
            }

            log.info("[Rustfs]文件下载成功: {} -> {}", downloadUrl, localPath);
        } catch (Exception e) {
            log.error("[Rustfs]文件下载异常, url={}, localPath={}", downloadUrl, localPath, e);
            throw new RuntimeException("文件下载失败", e);
        }
    }

    /**
     * 生成文件Key
     */
    public String generateKey() {
        String date = DateUtil.format(new Date(), "yyyy/MM/dd");
        return date + "/" + IdUtil.fastSimpleUUID();
    }

    /**
     * 生成文件Key（带扩展名）
     */
    public String generateKey(String fileName) {
        String date = DateUtil.format(new Date(), "yyyy/MM/dd");
        String uuid = IdUtil.fastSimpleUUID();
        String ext = StrUtil.subAfter(fileName, ".", true);
        if (StrUtil.isNotBlank(ext)) {
            return date + "/" + uuid + "." + ext;
        }
        return date + "/" + uuid;
    }

    /**
     * 生成报告文件Key
     */
    public String generateReportKey(String reportType) {
        String date = DateUtil.format(new Date(), "yyyy/MM/dd");
        String uuid = IdUtil.fastSimpleUUID();
        String prefix = StrUtil.isNotBlank(reportType) ? "reports/" + reportType : "reports";
        return prefix + "/" + date + "/" + uuid;
    }

    /**
     * 生成报告文件Key（带扩展名）
     */
    public String generateReportKey(String reportType, String fileName) {
        String date = DateUtil.format(new Date(), "yyyy/MM/dd");
        String uuid = IdUtil.fastSimpleUUID();
        String ext = StrUtil.subAfter(fileName, ".", true);
        String prefix = StrUtil.isNotBlank(reportType) ? "reports/" + reportType : "reports";
        if (StrUtil.isNotBlank(ext)) {
            return prefix + "/" + date + "/" + uuid + "." + ext;
        }
        return prefix + "/" + date + "/" + uuid;
    }

    // ======================== 私有方法 ========================

    private void doDownloadToFile(String bucket, String objectKey, String localFilePath) {
        try {
            Path targetPath = Paths.get(localFilePath);
            Files.createDirectories(targetPath.getParent());

            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(objectKey)
                    .build();

            s3Client.getObject(getObjectRequest, targetPath);

            log.info("[Rustfs]下载文件成功, bucket={}, key={}, path={}", bucket, objectKey, localFilePath);
        } catch (Exception e) {
            log.error("[Rustfs]下载文件异常, bucket={}, key={}, path={}", bucket, objectKey, localFilePath, e);
            throw new RuntimeException("文件下载失败", e);
        }
    }


    private String doGetPresignedUrl(String bucket, String objectKey, Long expireSeconds) {
        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(objectKey)
                    .build();

            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(java.time.Duration.ofSeconds(expireSeconds))
                    .getObjectRequest(getObjectRequest)
                    .build();

            String presignedUrl = s3Presigner.presignGetObject(presignRequest).url().toString();

            // 转换虚拟主机样式为路径样式: https://{bucket}.{host} -> https://{host}/{bucket}
            return convertToPathStyleUrl(presignedUrl, bucket);
        } catch (Exception e) {
            log.error("[Rustfs]获取临时链接异常, bucket={}, key={}", bucket, objectKey, e);
        }
        return null;
    }

    /**
     * 将虚拟主机样式URL转换为路径样式URL
     * 例如: https://yunnan.rustfs.wh-ge.com/yunnan/fd/user/xxx -> https://rustfs.wh-ge.com/yunnan/fd/user/xxx
     */
    private String convertToPathStyleUrl(String url, String bucket) {
        if (StrUtil.isBlank(url)) {
            return url;
        }
        try {
            java.net.URL urlObj = new java.net.URL(url);
            String host = urlObj.getHost();
            String path = urlObj.getPath();
            String query = urlObj.getQuery();

            // 提取实际域名（去掉bucket前缀）
            String actualHost = host;
            if (host.startsWith(bucket + ".")) {
                actualHost = host.substring(bucket.length() + 1);
            }

            // 如果路径已经以 /{bucket}/ 开头，直接使用路径；否则在前面加上 bucket
            String newPath;
            if (path.startsWith("/" + bucket + "/")) {
                newPath = path;
            } else {
                newPath = "/" + bucket + path;
            }

            String newUrl = urlObj.getProtocol() + "://" + actualHost + newPath;
            if (StrUtil.isNotBlank(query)) {
                newUrl += "?" + query;
            }
            return newUrl;
        } catch (Exception e) {
            log.warn("[Rustfs]URL转换失败, 使用原始URL: {}", url, e);
            return url;
        }
    }


    private String doCopyObject(String sourceBucket, String sourceKey, String targetBucket, String targetKey) {
        try {
            CopyObjectRequest copyObjectRequest = CopyObjectRequest.builder()
                    .sourceBucket(sourceBucket)
                    .sourceKey(sourceKey)
                    .destinationBucket(targetBucket)
                    .destinationKey(targetKey)
                    .build();

            s3Client.copyObject(copyObjectRequest);

            String publicUrl = buildPublicObjectUrl(targetKey);
            log.info("[Rustfs]拷贝文件成功: {}/{} -> {}/{}", sourceBucket, sourceKey, targetBucket, targetKey);
            return publicUrl;
        } catch (Exception e) {
            log.error("[Rustfs]拷贝文件异常", e);
            throw new RuntimeException("拷贝文件失败", e);
        }
    }

    private String buildObjectUrl(String bucket, String objectKey) {
        return serverUrl + "/" + bucket + "/" + objectKey;
    }

    private String buildPublicObjectUrl(String objectKey) {
        return serverUrl + "/" + publicBucket + "/" + objectKey;
    }


    public void getFile(HttpServletResponse response, String key) {
        ResponseInputStream<GetObjectResponse> object = s3Client.getObject(GetObjectRequest.builder().bucket(defaultBucket).key(key).build());
        GetObjectResponse meta = object.response();
        //3.设置响应头
        response.setContentType(meta.contentType());
        response.setContentLengthLong(meta.contentLength());
        response.setHeader("ETag", meta.eTag());
        try (OutputStream out = response.getOutputStream()) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = object.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
