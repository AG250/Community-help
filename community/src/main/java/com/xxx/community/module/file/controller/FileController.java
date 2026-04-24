package com.xxx.community.module.file.controller;

import com.xxx.community.common.result.Result;
import com.xxx.community.module.file.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器
 * 处理文件上传相关请求
 */
@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
@Tag(name = "文件上传")
public class FileController {

    private final FileService fileService;

    /**
     * 文件上传接口
     * @param file 待上传的文件
     * @param dir 存储目录（可选，默认为common）
     * @return 文件访问URL
     */
    @PostMapping("/upload")
    @Operation(summary = "文件上传")
    @Parameter(name = "file", description = "文件")
    @Parameter(name = "dir", description = "目录：avatar/post/lost等")
    public Result<String> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "dir", defaultValue = "common") String dir) {
        return Result.success(fileService.uploadFile(file, dir));
    }
}
