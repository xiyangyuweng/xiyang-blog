//接收前端传来的页码、每页条数，并计算 SQL 起始位置，这是原版带Thymeleaf用法，我要改一部分


package com.xiyang.my_blog.util;

import java.util.LinkedHashMap;
import java.util.Map;

// 新版分页查询参数，增加了参数校验和整数溢出保护。
public final class PageQueryUtil extends LinkedHashMap<String, Object> {

    // 当前页码，从 1 开始。
    private final int page;
    // 每页查询条数。
    private final int limit;

    // 接收分页参数和查询条件。
    public PageQueryUtil(Map<String, Object> params) {

        // 根据参数数量初始化 Map 容量。
        // 这托复杂的防爆我懒得改，先这样
        super(params == null ? 0 : params.size() + 3);

        // 不允许传入 null 参数。
        if (params == null) {
            throw new IllegalArgumentException("分页参数不能为空");
        }

        // 复制页码、每页条数和查询条件。
        this.putAll(params);

        // 读取并校验页码。
        this.page = parsePositiveInt(params.get("page"), "page");

        // 读取并校验每页条数。
        this.limit = parsePositiveInt(params.get("limit"), "limit");

        // 使用 long 计算偏移量，避免整数溢出。
        long start = Math.multiplyExact((long) (page - 1), limit);

        // 把计算后的参数放入 Map，供 MyBatis 使用。
        this.put("start", start);
        this.put("page", page);
        this.put("limit", limit);
    }


    public int getPage() {
        return page;
    }

    public int getLimit() {
        return limit;
    }



    // 读取正整数参数。
    private static int parsePositiveInt(Object value, String name) {

        // 参数不能为空。
        if (value == null) {
            throw new IllegalArgumentException(name + " 不能为空");
        }

        // 把 Integer、String 等类型统一转换成整数。
        int result;

        try {
            result = Integer.parseInt(value.toString().trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(name + " 必须是整数", exception);
        }

        // 页码和每页条数都必须大于 0。
        if (result <= 0) {
            throw new IllegalArgumentException(name + " 必须大于 0");
        }

        return result;
    }

    // 输出分页参数，方便日志调试。
    @Override
    public String toString() {
        return "PageQueryUtil{" +
                "page=" + page +
                ", limit=" + limit +
                ", start=" + get("start") +
                '}';
    }
}
