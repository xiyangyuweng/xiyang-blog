package com.xiyang.my_blog.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

// 验证统一 JSON 响应的生成规则。
class ResultGeneratorTest {

    @Test
    void createsSuccessResultWithData() {
        Result<String> result =
                ResultGenerator.genSuccessResult("data");

        assertEquals(200, result.getResultCode());
        assertEquals("SUCCESS", result.getMessage());
        assertEquals("data", result.getData());
    }

    @Test
    void createsEmptySuccessResult() {
        Result<Void> result = ResultGenerator.genSuccessResult();

        assertEquals(200, result.getResultCode());
        assertEquals("SUCCESS", result.getMessage());
        assertNull(result.getData());
    }

    @Test
    void createsBadRequestResultAndReplacesBlankMessage() {
        Result<Void> result = ResultGenerator.genFailResult(" ");

        assertEquals(400, result.getResultCode());
        assertEquals("FAIL", result.getMessage());
    }

    @Test
    void createsCustomErrorResult() {
        Result<Void> result =
                ResultGenerator.genErrorResult(404, "不存在");

        assertEquals(404, result.getResultCode());
        assertEquals("不存在", result.getMessage());
    }
}
