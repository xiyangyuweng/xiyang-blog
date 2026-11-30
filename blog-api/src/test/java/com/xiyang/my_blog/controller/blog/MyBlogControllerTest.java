package com.xiyang.my_blog.controller.blog;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.ShearCaptcha;
import com.xiyang.my_blog.entity.BlogComment;
import com.xiyang.my_blog.controller.VO.BlogListVO;
import com.xiyang.my_blog.entity.BlogCategory;
import com.xiyang.my_blog.entity.BlogTagCount;
import com.xiyang.my_blog.service.BlogService;
import com.xiyang.my_blog.service.CategoryService;
import com.xiyang.my_blog.service.CommentService;
import com.xiyang.my_blog.service.LinkService;
import com.xiyang.my_blog.service.TagService;
import com.xiyang.my_blog.util.PageResult;
import com.xiyang.my_blog.util.Result;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

// 验证公开 Controller 的 JSON 包装和 HTTP 状态码。
@ExtendWith(MockitoExtension.class)
class MyBlogControllerTest {

    @Mock
    private BlogService blogService;

    @Mock
    private CategoryService categoryService;

    @Mock
    private TagService tagService;

    @Mock
    private CommentService commentService;

    @Mock
    private LinkService linkService;

    @Test
    void listWrapsFirstPageInResult() {
        PageResult<BlogListVO> pageResult = pageResult();

        when(blogService.getBlogsForIndexPage(1))
                .thenReturn(pageResult);

        Result<PageResult<BlogListVO>> result =
                controller().list();

        assertEquals(200, result.getResultCode());
        assertEquals(1, result.getData().getTotalCount());
    }

    @Test
    void detailReturnsNotFoundWhenServiceReturnsNull() {
        when(blogService.getBlogDetail(99L)).thenReturn(null);

        ResponseEntity<Result<com.xiyang.my_blog.controller.VO.BlogDetailVO>>
                response = controller().detail(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().getResultCode());
    }

    @Test
    void categoryReturnsNotFoundWhenCategoryDoesNotExist() {
        when(blogService.getBlogsPageByCategory("missing", 1))
                .thenReturn(null);

        ResponseEntity<Result<PageResult<BlogListVO>>> response =
                controller().category("missing", 1);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().getResultCode());
    }

    @Test
    void searchRejectsBlankKeyword() {
        ResponseEntity<Result<PageResult<BlogListVO>>> response =
                controller().search(" ", 1);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getResultCode());
        verifyNoInteractions(blogService);
    }

    @Test
    void categoriesAndTagsReturnServiceData() {
        BlogCategory category = new BlogCategory();
        category.setCategoryId(1);

        BlogTagCount tagCount = new BlogTagCount();
        tagCount.setTagId(2);

        when(categoryService.getAllCategories())
                .thenReturn(List.of(category));
        when(tagService.getBlogTagCountForIndex())
                .thenReturn(List.of(tagCount));

        MyBlogController controller = controller();

        Result<List<BlogCategory>> categories =
                controller.categories();
        Result<List<BlogTagCount>> tags = controller.tags();

        assertEquals(1, categories.getData().size());
        assertEquals(1, tags.getData().size());
    }

    @Test
    void commentRequiresCaptchaFromSession() {
        MockHttpServletRequest request =
                new MockHttpServletRequest();

        Result<Boolean> result = controller().comment(
                1L,
                "1234",
                "测试用户",
                "test@example.com",
                "",
                "测试评论",
                request
        );

        assertEquals(400, result.getResultCode());
        verifyNoInteractions(commentService);
    }

    @Test
    void commentSavesValidComment() {
        ShearCaptcha captcha = CaptchaUtil.createShearCaptcha(
                150,
                30,
                4,
                2
        );

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("verifyCode", captcha);

        MockHttpServletRequest request =
                new MockHttpServletRequest();
        request.setSession(session);

        when(commentService.addComment(any(BlogComment.class)))
                .thenReturn(true);

        Result<Boolean> result = controller().comment(
                1L,
                captcha.getCode(),
                "测试用户",
                "test@example.com",
                "https://example.com",
                "测试评论",
                request
        );

        assertEquals(200, result.getResultCode());
        assertTrue(result.getData());

        ArgumentCaptor<BlogComment> captor =
                ArgumentCaptor.forClass(BlogComment.class);
        verify(commentService).addComment(captor.capture());

        BlogComment comment = captor.getValue();
        assertEquals(1L, comment.getBlogId());
        assertEquals("测试用户", comment.getCommentator());
        assertEquals("https://example.com", comment.getWebsiteUrl());
    }

    private MyBlogController controller() {
        return new MyBlogController(
                blogService,
                categoryService,
                tagService,
                commentService,
                linkService
        );
    }

    private PageResult<BlogListVO> pageResult() {
        BlogListVO blogListVO = new BlogListVO();
        blogListVO.setBlogId(1L);
        blogListVO.setBlogTitle("测试文章");

        return new PageResult<>(
                List.of(blogListVO),
                1,
                8,
                1
        );
    }
}
