package com.example.zhihuclone.util;

import com.example.zhihuclone.config.COSConfig;
import com.example.zhihuclone.exception.BusinessException;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.model.PutObjectResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class COSUtil {
    private final COSClient cosClient;
    private final COSConfig cosConfig;

    /**
     * 上传文件到COS
     * 
     * @param file   文件
     * @param folder 文件夹路径，例如：avatar/
     * @return 文件访问URL
     */
    public String uploadFile(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new BusinessException("文件名不能为空");
        }

        // 生成唯一文件名
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String fileName = folder + UUID.randomUUID().toString() + extension;

        try {
            // 设置文件元数据
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(file.getContentType());
            metadata.setContentLength(file.getSize());

            // 获取文件输入流
            InputStream inputStream = file.getInputStream();

            // 创建上传请求
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    cosConfig.getBucketName(),
                    fileName,
                    inputStream,
                    metadata);

            // 上传文件
            PutObjectResult putObjectResult = cosClient.putObject(putObjectRequest);
            if (putObjectResult == null) {
                throw new BusinessException("文件上传失败");
            }

            // 返回文件访问URL
            return cosConfig.getUrlPrefix() + "/" + fileName;
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new BusinessException("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 从COS删除文件
     * 
     * @param fileUrl 文件URL
     */
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || !fileUrl.startsWith(cosConfig.getUrlPrefix())) {
            throw new BusinessException("无效的文件URL");
        }

        try {
            // 从URL中提取对象键
            String objectKey = fileUrl.substring(cosConfig.getUrlPrefix().length() + 1);
            cosClient.deleteObject(cosConfig.getBucketName(), objectKey);
        } catch (Exception e) {
            log.error("文件删除失败", e);
            throw new BusinessException("文件删除失败：" + e.getMessage());
        }
    }
}