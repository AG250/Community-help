package com.xxx.community.module.file.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件服务接口
 * 定义文件上传的相关操作
 */
public interface FileService {

    /**
     * 上传文件到阿里云OSS
     * @param file 待上传的文件
     * @param dir 存储目录（如avatar、post、lost等）
     * @return 文件的访问URL
     */
    String uploadFile(MultipartFile file, String dir);
}
