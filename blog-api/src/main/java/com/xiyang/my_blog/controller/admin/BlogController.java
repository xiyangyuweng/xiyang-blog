package com.xiyang.my_blog.controller.admin;

import com.xiyang.my_blog.entity.Blog;
import com.xiyang.my_blog.service.BlogService;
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

// 后台文章管理接口。
@RestController
@RequestMapping("/api/admin/blogs")
public class BlogController {

    // 默认后台分页大小。
    private static final int DEFAULT_PAGE_SIZE = 10;

    // 文章业务接口。
    private final BlogService blogService;

    // 单一构造方法由 Spring 自动注入。
    public BlogController(BlogService blogService) {
        this.blogService = blogService;
    }

    // 分页查询后台文章。
    @GetMapping
    public Result<?> list(
            @RequestParam Map<String, Object> params) {

        params.putIfAbsent("page", 1);
        params.putIfAbsent("limit", DEFAULT_PAGE_SIZE);

        PageQueryUtil pageUtil = new PageQueryUtil(params);
        return ResultGenerator.genSuccessResult(
                blogService.getBlogsPage(pageUtil)
        );
    }

    // 根据 ID 查询文章编辑数据。
    @GetMapping("/{id}")
    public Result<Blog> detail(
            @PathVariable("id") Long id) {

        Blog blog = blogService.getBlogById(id);

        if (blog == null) {
            return ResultGenerator.genErrorResult(
                    404,
                    "文章不存在"
            );
        }

        return ResultGenerator.genSuccessResult(blog);
    }

    // 新增文章。
    @PostMapping
    public Result<Long> save(
            @RequestBody Blog blog) {

        String validationMessage = validateBlog(blog);

        if (validationMessage != null) {
            return ResultGenerator.genFailResult(validationMessage);
        }

        String result = blogService.saveBlog(blog);

        if (!"success".equals(result)) {
            return ResultGenerator.genFailResult(result);
        }

        return ResultGenerator.genSuccessResult(blog.getBlogId());
    }

    // 修改文章。
    @PutMapping("/{id}")
    public Result<Boolean> update(
            @PathVariable("id") Long id,
            @RequestBody Blog blog) {

        if (id == null || id <= 0) {
            return ResultGenerator.genFailResult("文章 ID 不合法");
        }

        String validationMessage = validateBlog(blog);

        if (validationMessage != null) {
            return ResultGenerator.genFailResult(validationMessage);
        }

        blog.setBlogId(id);
        String result = blogService.updateBlog(blog);

        if (!"success".equals(result)) {
            return ResultGenerator.genFailResult(result);
        }

        return ResultGenerator.genSuccessResult(true);
    }

    // 软删除文章。
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(
            @PathVariable("id") Long id) {

        if (id == null || id <= 0) {
            return ResultGenerator.genFailResult("文章 ID 不合法");
        }

        if (!blogService.deleteBlog(id)) {
            return ResultGenerator.genFailResult("文章不存在或删除失败");
        }

        return ResultGenerator.genSuccessResult(true);
    }

    // 校验文章提交时的必填字段和字段长度。
    private String validateBlog(Blog blog) {

        if (blog == null) {
            return "文章数据不能为空";
        }

        if (!StringUtils.hasText(blog.getBlogTitle())) {
            return "请输入文章标题";
        }

        if (blog.getBlogTitle().length() > 200) {
            return "文章标题不能超过 200 个字符";
        }

        if (blog.getBlogCategoryId() == null) {
            return "请选择文章分类";
        }

        if (!StringUtils.hasText(blog.getBlogTags())) {
            return "请输入文章标签";
        }

        if (blog.getBlogTags().length() > 200) {
            return "文章标签不能超过 200 个字符";
        }

        if (!StringUtils.hasText(blog.getBlogCoverImage())) {
            return "请上传文章封面";
        }

        if (!StringUtils.hasText(blog.getBlogContent())) {
            return "请输入文章内容";
        }

        if (blog.getBlogStatus() == null) {
            return "请选择文章状态";
        }

        if (blog.getEnableComment() == null) {
            return "请选择是否允许评论";
        }

        return null;
    }
}
