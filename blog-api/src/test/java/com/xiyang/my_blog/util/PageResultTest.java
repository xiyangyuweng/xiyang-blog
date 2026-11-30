package com.xiyang.my_blog.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// 验证分页结果的总页数计算。
class PageResultTest {

    @Test
    void roundsTotalPagesUp() {
        PageResult<String> result = new PageResult<>(
                List.of("a", "b"),
                17,
                8,
                2
        );

        assertEquals(17, result.getTotalCount());
        assertEquals(8, result.getPageSize());
        assertEquals(3, result.getTotalPage());
        assertEquals(2, result.getCurrPage());
        assertEquals(List.of("a", "b"), result.getList());
    }

    @Test
    void emptyDataHasZeroPages() {
        PageResult<String> result = new PageResult<>(
                List.of(),
                0,
                8,
                1
        );

        assertEquals(0, result.getTotalPage());
    }
}
