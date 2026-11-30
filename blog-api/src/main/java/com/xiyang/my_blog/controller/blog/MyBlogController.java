// 公开文章、分类、标签和搜索接口。


package com.xiyang.my_blog.controller.blog;

import cn.hutool.captcha.ShearCaptcha;
import com.xiyang.my_blog.controller.VO.BlogDetailVO;
import com.xiyang.my_blog.controller.VO.BlogListVO;
import com.xiyang.my_blog.entity.BlogComment;
import com.xiyang.my_blog.entity.BlogCategory;
import com.xiyang.my_blog.entity.BlogLink;
import com.xiyang.my_blog.entity.BlogTagCount;
import com.xiyang.my_blog.service.BlogService;
import com.xiyang.my_blog.service.CategoryService;
import com.xiyang.my_blog.service.CommentService;
import com.xiyang.my_blog.service.LinkService;
import com.xiyang.my_blog.service.TagService;
import com.xiyang.my_blog.util.MyBlogUtils;
import com.xiyang.my_blog.util.PageResult;
import com.xiyang.my_blog.util.PatternUtil;
import com.xiyang.my_blog.util.Result;
import com.xiyang.my_blog.util.ResultGenerator;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// 公开 JSON 接口，使用完整路径避免不同资源的 URL 互相拼接。
@RestController
public class MyBlogController {

    // 验证码在 Session 中使用的属性名，与 CommonController 保持一致。
    private static final String VERIFY_CODE_SESSION_KEY = "verifyCode";

    // 单条评论的最大长度，对应数据库的 varchar(200)。
    private static final int COMMENT_MAX_LENGTH = 200;

    // 文章业务接口。
    private final BlogService blogService;

    // 分类业务接口。
    private final CategoryService categoryService;

    // 标签业务接口。
    private final TagService tagService;

    // 评论业务接口。
    private final CommentService commentService;

    // 友情链接业务接口。
    private final LinkService linkService;

    // 单一构造方法由 Spring 自动注入。
    public MyBlogController(
            BlogService blogService,
            CategoryService categoryService,
            TagService tagService,
            CommentService commentService,
            LinkService linkService) {

        this.blogService = blogService;
        this.categoryService = categoryService;
        this.tagService = tagService;
        this.commentService = commentService;
        this.linkService = linkService;
    }

    // 获取第一页文章列表。
    @GetMapping("/api/public/blogs")
    public Result<PageResult<BlogListVO>> list() {
        return getBlogsPage(1);
    }

    // 获取指定页码的文章列表。
    @GetMapping("/api/public/blogs/page/{pageNum}")
    public Result<PageResult<BlogListVO>> page(
            @PathVariable("pageNum") int pageNum) {
        return getBlogsPage(pageNum);
    }

    // 根据文章 ID 获取文章详情。
    @GetMapping("/api/public/blogs/{blogId}")
    public ResponseEntity<Result<BlogDetailVO>> detail(
            @PathVariable("blogId") Long blogId) {

        // 文章 ID 必须大于 0。
        if (blogId == null || blogId <= 0) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ResultGenerator.genErrorResult(
                            400,
                            "blogId 必须大于 0"
                    ));
        }

        BlogDetailVO detailVO = blogService.getBlogDetail(blogId);

        // 文章不存在或未发布时返回 404。
        if (detailVO == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(ResultGenerator.genErrorResult(
                            404,
                            "文章不存在或未发布"
                    ));
        }

        return ResponseEntity.ok(
                ResultGenerator.genSuccessResult(detailVO)
        );
    }

    // 提交待审核评论。
    @PostMapping("/api/public/blogs/comment")
    public Result<Boolean> comment(
            @RequestParam("blogId") Long blogId,
            @RequestParam("verifyCode") String verifyCode,
            @RequestParam("commentator") String commentator,
            @RequestParam("email") String email,
            @RequestParam(
                    value = "websiteUrl",
                    required = false
            ) String websiteUrl,
            @RequestParam("commentBody") String commentBody,
            HttpServletRequest request) {

        // 验证码不能为空。
        if (!StringUtils.hasText(verifyCode)) {
            return ResultGenerator.genFailResult("验证码不能为空");
        }

        // 评论请求不应该主动创建新 Session。
        HttpSession session = request.getSession(false);

        // 从 Session 中读取验证码对象。
        ShearCaptcha captcha = session == null
                ? null
                : (ShearCaptcha) session.getAttribute(
                        VERIFY_CODE_SESSION_KEY
                );

        // 验证码不存在或输入错误时拒绝提交。
        if (captcha == null || !captcha.verify(verifyCode)) {
            return ResultGenerator.genFailResult("验证码错误");
        }

        // 文章 ID 必须大于 0。
        if (blogId == null || blogId <= 0) {
            return ResultGenerator.genFailResult("文章 ID 不合法");
        }

        // 评论者名称不能为空。
        if (!StringUtils.hasText(commentator)) {
            return ResultGenerator.genFailResult("请输入称呼");
        }

        // 邮箱不能为空。
        if (!StringUtils.hasText(email)) {
            return ResultGenerator.genFailResult("请输入邮箱地址");
        }

        // 检查基本邮箱格式。
        if (!PatternUtil.isEmail(email)) {
            return ResultGenerator.genFailResult(
                    "请输入正确的邮箱地址"
            );
        }

        // 评论内容不能为空。
        if (!StringUtils.hasText(commentBody)) {
            return ResultGenerator.genFailResult("请输入评论内容");
        }

        // 评论内容不能超过数据库字段长度。
        if (commentBody.trim().length() > COMMENT_MAX_LENGTH) {
            return ResultGenerator.genFailResult("评论内容过长");
        }

        // 创建待插入的评论对象。
        BlogComment comment = new BlogComment();

        // 设置文章、评论者、邮箱和正文。
        comment.setBlogId(blogId);
        comment.setCommentator(
                MyBlogUtils.cleanString(commentator)
        );
        comment.setEmail(MyBlogUtils.cleanString(email));
        comment.setCommentBody(
                MyBlogUtils.cleanString(commentBody)
        );

        // 网站地址可选，只保存合法的 HTTP 或 HTTPS 地址。
        if (PatternUtil.isURL(websiteUrl)) {
            comment.setWebsiteUrl(
                    MyBlogUtils.cleanString(websiteUrl)
            );
        }

        // 写入评论，评论状态和创建时间使用数据库默认值。
        Boolean saved = commentService.addComment(comment);

        if (!Boolean.TRUE.equals(saved)) {
            return ResultGenerator.genFailResult("评论提交失败");
        }

        return ResultGenerator.genSuccessResult(true);
    }

    // 根据自定义文章路径获取详情。
    @GetMapping("/api/public/article/{subUrl}")
    public ResponseEntity<Result<BlogDetailVO>> article(
            @PathVariable("subUrl") String subUrl) {

        if (!StringUtils.hasText(subUrl)) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ResultGenerator.genErrorResult(
                            400,
                            "文章路径不能为空"
                    ));
        }

        BlogDetailVO detailVO =
                blogService.getBlogDetailBySubUrl(subUrl);

        if (detailVO == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(ResultGenerator.genErrorResult(
                            404,
                            "文章不存在或未发布"
                    ));
        }

        return ResponseEntity.ok(
                ResultGenerator.genSuccessResult(detailVO)
        );
    }

    // 查询全部公开分类。
    @GetMapping("/api/public/categories")
    public Result<List<BlogCategory>> categories() {
        return ResultGenerator.genSuccessResult(
                categoryService.getAllCategories()
        );
    }

    // 查询热门标签及文章数量。
    @GetMapping("/api/public/tags")
    public Result<List<BlogTagCount>> tags() {
        return ResultGenerator.genSuccessResult(
                tagService.getBlogTagCountForIndex()
        );
    }

    // 查询按类别分组的公开友情链接。
    @GetMapping("/api/public/links")
    public Result<?> links() {
        return ResultGenerator.genSuccessResult(
                linkService.getLinksForLinkPage()
        );
    }

    // 根据分类名称分页查询文章。
    @GetMapping("/api/public/category/{categoryName}")
    public ResponseEntity<Result<PageResult<BlogListVO>>> category(
            @PathVariable("categoryName") String categoryName,
            @RequestParam(
                    value = "page",
                    defaultValue = "1"
            ) int page) {

        if (!StringUtils.hasText(categoryName)) {
            return badRequestPage("分类名称不能为空");
        }

        if (page < 1) {
            return badRequestPage("page 必须大于 0");
        }

        PageResult<BlogListVO> pageResult =
                blogService.getBlogsPageByCategory(
                        categoryName,
                        page
                );

        return pageResponse(
                pageResult,
                "分类不存在"
        );
    }

    // 根据标签名称分页查询文章。
    @GetMapping("/api/public/tag/{tagName}")
    public ResponseEntity<Result<PageResult<BlogListVO>>> tag(
            @PathVariable("tagName") String tagName,
            @RequestParam(
                    value = "page",
                    defaultValue = "1"
            ) int page) {

        if (!StringUtils.hasText(tagName)) {
            return badRequestPage("标签名称不能为空");
        }

        if (page < 1) {
            return badRequestPage("page 必须大于 0");
        }

        PageResult<BlogListVO> pageResult =
                blogService.getBlogsPageByTag(tagName, page);

        return pageResponse(
                pageResult,
                "标签不存在"
        );
    }

    // 根据关键字分页搜索文章。
    @GetMapping("/api/public/search/{keyword}")
    public ResponseEntity<Result<PageResult<BlogListVO>>> search(
            @PathVariable("keyword") String keyword,
            @RequestParam(
                    value = "page",
                    defaultValue = "1"
            ) int page) {

        if (!StringUtils.hasText(keyword)) {
            return badRequestPage("搜索关键字不能为空");
        }

        if (page < 1) {
            return badRequestPage("page 必须大于 0");
        }

        PageResult<BlogListVO> pageResult =
                blogService.getBlogsPageBySearch(keyword, page);

        return ResponseEntity.ok(
                ResultGenerator.genSuccessResult(pageResult)
        );
    }

    // 构建首页文章列表成功响应。
    private Result<PageResult<BlogListVO>> getBlogsPage(
            int pageNum) {

        return ResultGenerator.genSuccessResult(
                blogService.getBlogsForIndexPage(pageNum)
        );
    }

    // 构建筛选分页的成功或未找到响应。
    private ResponseEntity<Result<PageResult<BlogListVO>>> pageResponse(
            PageResult<BlogListVO> pageResult,
            String notFoundMessage) {

        if (pageResult == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(ResultGenerator.genErrorResult(
                            404,
                            notFoundMessage
                    ));
        }

        return ResponseEntity.ok(
                ResultGenerator.genSuccessResult(pageResult)
        );
    }

    // 构建分页参数错误响应。
    private ResponseEntity<Result<PageResult<BlogListVO>>> badRequestPage(
            String message) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ResultGenerator.genErrorResult(
                        400,
                        message
                ));
    }

}
