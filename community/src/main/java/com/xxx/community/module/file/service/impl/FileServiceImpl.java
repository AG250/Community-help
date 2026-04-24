package com.xxx.community.module.file.service.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.ObjectMetadata;
import com.xxx.community.common.exception.BusinessException;
import com.xxx.community.config.oss.OssConfig;
import com.xxx.community.module.file.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

/**
 * 文件服务实现类
 * 实现文件上传到阿里云OSS的功能
 */
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final OSS ossClient;
    private final OssConfig ossConfig;

    /**
     * 上传文件到阿里云OSS
     * @param file 待上传的文件
     * @param dir 存储目录
     * @return 文件的访问URL
     */
    @Override
    public String uploadFile(MultipartFile file, String dir) {
        if (file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        // 生成唯一的文件名
        String objectName = dir + "/" + UUID.randomUUID().toString().replace("-", "") + extension;

        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentType(file.getContentType());
        metadata.setContentLength(file.getSize());

        try {
            ossClient.putObject(ossConfig.getBucketName(), objectName, file.getInputStream(), metadata);
        } catch (IOException e) {
            throw new BusinessException("文件上传失败");
        }

        // 构建OSS访问URL
        // 格式: https://bucketName.endpoint/objectName
        String endpoint = ossConfig.getEndpoint();
        // 移除endpoint中可能包含的http://或https://前缀
        if (endpoint.startsWith("http://")) {
            endpoint = endpoint.substring(7);
        } else if (endpoint.startsWith("https://")) {
            endpoint = endpoint.substring(8);
        }
        
        return "https://" + ossConfig.getBucketName() + "." + endpoint + "/" + objectName;
    }
}
