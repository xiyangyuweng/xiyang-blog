package com.xiyang.my_blog.util;

import org.springframework.util.StringUtils;

import java.net.URI;
import java.util.regex.Pattern;

// 常用输入格式校验工具。
public final class PatternUtil {

    // 基础邮箱格式。
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$",
            Pattern.CASE_INSENSITIVE
    );

    // 只允许中英文和数字。
    private static final Pattern KEYWORD_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9\\u4E00-\\u9FA5]+$"
    );

    private PatternUtil() {
    }

    // 判断字符串是否符合基础邮箱格式。
    public static boolean isEmail(String email) {

        if (!StringUtils.hasText(email)) {
            return false;
        }

        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    // 判断字符串是否为合法的 HTTP 或 HTTPS 地址。
    public static boolean isURL(String url) {

        if (!StringUtils.hasText(url)) {
            return false;
        }

        try {
            URI uri = URI.create(url.trim());
            String scheme = uri.getScheme();

            boolean supportedScheme =
                    "http".equalsIgnoreCase(scheme)
                            || "https".equalsIgnoreCase(scheme);

            return supportedScheme
                    && StringUtils.hasText(uri.getHost());
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    // 判断关键字是否只包含中英文和数字。
    public static boolean validKeyword(String keyword) {

        if (!StringUtils.hasText(keyword)) {
            return false;
        }

        return KEYWORD_PATTERN.matcher(keyword.trim()).matches();
    }
}
