package com.xiyang.my_blog.controller.admin;

import com.xiyang.my_blog.entity.BlogCategory;
import com.xiyang.my_blog.service.CategoryService;
import com.xiyang.my_blog.util.PageQueryUtil;
import com.xiyang.my_blog.util.Result;
import com.xiyang.my_blog.util.ResultGenerator;

import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// 后台分类管理接口。
@RestController
@RequestMapping("/api/admin/categories")
public class CategoryController {

    // 默认分页大小。
    private static final int DEFAULT_PAGE_SIZE = 10;

    // 分类业务接口。
    private final CategoryService categoryService;

    // 单一构造方法由 Spring 自动注入。
    public CategoryController(
            CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // 分页查询分类。
    @GetMapping
    public Result<?> list(
            @RequestParam Map<String, Object> params) {

        params.putIfAbsent("page", 1);
        params.putIfAbsent("limit", DEFAULT_PAGE_SIZE);

        return ResultGenerator.genSuccessResult(
                categoryService.getBlogCategoryPage(
                        new PageQueryUtil(params)
                )
        );
    }

    // 新增分类。
    @PostMapping
    public Result<Boolean> save(
            @RequestBody BlogCategory category) {

        String validationMessage = validate(category);

        if (validationMessage != null) {
            return ResultGenerator.genFailResult(validationMessage);
        }

        if (!categoryService.saveCategory(
                category.getCategoryName(),
                category.getCategoryIcon())) {
            return ResultGenerator.genFailResult("分类名称重复");
        }

        return ResultGenerator.genSuccessResult(true);
    }

    // 修改分类。
    @PutMapping("/{id}")
    public Result<Boolean> update(
            @PathVariable("id") Integer id,
            @RequestBody BlogCategory category) {

        if (id == null || id <= 0) {
            return ResultGenerator.genFailResult("分类 ID 不合法");
        }

        String validationMessage = validate(category);

        if (validationMessage != null) {
            return ResultGenerator.genFailResult(validationMessage);
        }

        if (!categoryService.updateCategory(
                id,
                category.getCategoryName(),
                category.getCategoryIcon())) {
            return ResultGenerator.genFailResult(
                    "分类不存在或名称重复"
            );
        }

        return ResultGenerator.genSuccessResult(true);
    }

    // 删除分类，关联文章移动到默认分类。
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(
            @PathVariable("id") Integer id) {

        if (id == null || id <= 0) {
            return ResultGenerator.genFailResult("分类 ID 不合法");
        }

        if (!categoryService.deleteBatch(new Integer[]{id})) {
            return ResultGenerator.genFailResult("分类删除失败");
        }

        return ResultGenerator.genSuccessResult(true);
    }

    // 校验分类必要字段。
    private String validate(BlogCategory category) {

        if (category == null) {
            return "分类数据不能为空";
        }

        if (!StringUtils.hasText(category.getCategoryName())) {
            return "请输入分类名称";
        }

        if (!StringUtils.hasText(category.getCategoryIcon())) {
            return "请选择分类图标";
        }

        return null;
    }
}
