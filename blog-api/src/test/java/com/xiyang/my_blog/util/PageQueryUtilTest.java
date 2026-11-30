package com.xiyang.my_blog.util;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// 验证分页参数的转换、偏移量计算和非法参数处理。
class PageQueryUtilTest {

    @Test
    void calculatesOffsetAndCopiesFilters() {
        Map<String, Object> params = new HashMap<>();
        params.put("page", "2");
        params.put("limit", "8");
        params.put("keyword", "Java");

        PageQueryUtil pageUtil = new PageQueryUtil(params);

        assertEquals(2, pageUtil.getPage());
        assertEquals(8, pageUtil.getLimit());
        assertEquals(2, pageUtil.get("page"));
        assertEquals(8, pageUtil.get("limit"));
        assertEquals(8L, pageUtil.get("start"));
        assertEquals("Java", pageUtil.get("keyword"));
    }

    @Test
    void rejectsMissingPage() {
        Map<String, Object> params = new HashMap<>();
        params.put("limit", 8);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PageQueryUtil(params)
        );

        assertEquals("page 不能为空", exception.getMessage());
    }

    @Test
    void rejectsNonNumericLimit() {
        Map<String, Object> params = new HashMap<>();
        params.put("page", 1);
        params.put("limit", "abc");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PageQueryUtil(params)
        );

        assertEquals("limit 必须是整数", exception.getMessage());
    }

    @Test
    void rejectsNonPositivePage() {
        Map<String, Object> params = new HashMap<>();
        params.put("page", 0);
        params.put("limit", 8);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new PageQueryUtil(params)
        );

        assertEquals("page 必须大于 0", exception.getMessage());
    }
}
