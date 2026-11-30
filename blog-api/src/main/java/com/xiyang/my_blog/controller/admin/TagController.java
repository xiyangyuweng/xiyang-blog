package com.xiyang.my_blog.controller.admin;

import com.xiyang.my_blog.service.TagService;
import com.xiyang.my_blog.util.PageQueryUtil;
import com.xiyang.my_blog.util.Result;
import com.xiyang.my_blog.util.ResultGenerator;

import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// 后台标签管理接口。
@RestController
@RequestMapping("/api/admin/tags")
public class TagController {

    // 默认分页大小。
    private static final int DEFAULT_PAGE_SIZE = 10;

    // 标签业务接口。
    private final TagService tagService;

    // 单一构造方法由 Spring 自动注入。
    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    // 分页查询标签。
    @GetMapping
    public Result<?> list(
            @RequestParam Map<String, Object> params) {

        params.putIfAbsent("page", 1);
        params.putIfAbsent("limit", DEFAULT_PAGE_SIZE);

        return ResultGenerator.genSuccessResult(
                tagService.getBlogTagPage(
                        new PageQueryUtil(params)
                )
        );
    }

    // 新增标签。
    @PostMapping
    public Result<Boolean> save(
            @RequestParam("tagName") String tagName) {

        if (!StringUtils.hasText(tagName)) {
            return ResultGenerator.genFailResult("请输入标签名称");
        }

        if (!tagService.saveTag(tagName)) {
            return ResultGenerator.genFailResult("标签名称重复");
        }

        return ResultGenerator.genSuccessResult(true);
    }

    // 删除没有文章关联的标签。
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(
            @PathVariable("id") Integer id) {

        if (id == null || id <= 0) {
            return ResultGenerator.genFailResult("标签 ID 不合法");
        }

        if (!tagService.deleteBatch(new Integer[]{id})) {
            return ResultGenerator.genFailResult(
                    "标签仍有关联文章或删除失败"
            );
        }

        return ResultGenerator.genSuccessResult(true);
    }
}
