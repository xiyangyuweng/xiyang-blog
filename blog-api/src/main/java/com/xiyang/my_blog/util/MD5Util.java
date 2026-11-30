package com.xiyang.my_blog.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

// MD5 摘要工具，用于兼容原项目的管理员密码存储格式。
public final class MD5Util {

    private MD5Util() {
    }

    // 把字符串编码为 UTF-8 MD5 小写十六进制摘要。
    public static String encode(String source) {

        if (source == null) {
            return null;
        }

        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] hash = digest.digest(
                    source.getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder result = new StringBuilder(
                    hash.length * 2
            );

            for (byte value : hash) {
                result.append(
                        String.format("%02x", value & 0xff)
                );
            }

            return result.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "当前运行环境不支持 MD5",
                    exception
            );
        }
    }
}
