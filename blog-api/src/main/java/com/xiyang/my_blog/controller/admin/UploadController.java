package com.xiyang.my_blog.controller.admin;

import com.xiyang.my_blog.config.Constants;
import com.xiyang.my_blog.util.MyBlogUtils;
import com.xiyang.my_blog.util.Result;
import com.xiyang.my_blog.util.ResultGenerator;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

// 后台上传接口。
@RestController
@RequestMapping("/api/admin/upload")
public class UploadController {

    // 单张图片最大 10MB。
    private static final long MAX_IMAGE_SIZE = 10L * 1024 * 1024;

    // 上传一张图片并返回可访问地址。
    @PostMapping("/file")
    public Result<String> upload(
            @RequestParam("file") MultipartFile file) {

        if (file == null || file.isEmpty()) {
            return ResultGenerator.genFailResult("请选择要上传的文件");
        }

        if (file.getSize() > MAX_IMAGE_SIZE) {
            return ResultGenerator.genFailResult(
                    "图片不能超过 10MB"
            );
        }

        String extension = MyBlogUtils.getFileExtension(
                file.getOriginalFilename()
        );

        if (!MyBlogUtils.isImageExtension(extension)) {
            return ResultGenerator.genFailResult(
                    "只允许上传 jpg、jpeg、png、gif 或 webp 图片"
            );
        }

        String fileName = UUID.randomUUID()
                .toString()
                .replace("-", "")
                + "."
                + extension;

        Path uploadDirectory = Path.of(
                Constants.FILE_UPLOAD_DIC
        ).toAbsolutePath().normalize();

        Path destination = uploadDirectory
                .resolve(fileName)
                .normalize();

        if (!destination.startsWith(uploadDirectory)) {
            return ResultGenerator.genFailResult("文件路径不合法");
        }

        try {
            Files.createDirectories(uploadDirectory);
            file.transferTo(destination);
        } catch (IOException | IllegalStateException exception) {
            return ResultGenerator.genFailResult("图片上传失败");
        }

        String url = "/upload/" + fileName;

        return ResultGenerator.genSuccessResult(url);
    }
}
