package com.xiyang.my_blog.util;

import org.springframework.util.StringUtils;

import java.util.Locale;
import java.util.Set;

// 博客通用工具。
public final class MyBlogUtils {

    // 允许上传的图片扩展名。
    private static final Set<String> IMAGE_EXTENSIONS = Set.of(
            "jpg",
            "jpeg",
            "png",
            "gif",
            "webp"
    );

    private MyBlogUtils() {
    }

    // 清理纯文本首尾空白，并移除控制字符。
    public static String cleanString(String value) {

        if (!StringUtils.hasText(value)) {
            return "";
        }

        return value.trim().replaceAll(
                "[\\p{Cntrl}&&[^\r\n\t]]",
                ""
        );
    }

    // 获取小写文件扩展名，不包含点。
    public static String getFileExtension(String fileName) {

        if (!StringUtils.hasText(fileName)) {
            return "";
        }

        int dotIndex = fileName.lastIndexOf('.');

        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            return "";
        }

        return fileName.substring(dotIndex + 1)
                .toLowerCase(Locale.ROOT);
    }

    // 判断扩展名是否为允许的图片格式。
    public static boolean isImageExtension(String extension) {
        return IMAGE_EXTENSIONS.contains(extension);
    }
}
