package com.xiyang.my_blog.service.impl;

import com.xiyang.my_blog.controller.VO.BlogListVO;
import com.xiyang.my_blog.controller.VO.BlogDetailVO;
import com.xiyang.my_blog.dao.BlogCommentMapper;
import com.xiyang.my_blog.dao.BlogCategoryMapper;
import com.xiyang.my_blog.dao.BlogMapper;
import com.xiyang.my_blog.dao.BlogTagMapper;
import com.xiyang.my_blog.dao.BlogTagRelationMapper;
import com.xiyang.my_blog.entity.Blog;
import com.xiyang.my_blog.entity.BlogCategory;
import com.xiyang.my_blog.entity.BlogTag;
import com.xiyang.my_blog.util.PageQueryUtil;
import com.xiyang.my_blog.util.PageResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// 验证公开文章筛选分页的业务行为。
@ExtendWith(MockitoExtension.class)
class BlogServiceImplTest {

    @Mock
    private BlogMapper blogMapper;

    @Mock
    private BlogCategoryMapper blogCategoryMapper;

    @Mock
    private BlogTagMapper blogTagMapper;

    @Mock
    private BlogCommentMapper blogCommentMapper;

    @Mock
    private BlogTagRelationMapper blogTagRelationMapper;

    @Test
    void tagPageUsesTagIdAndReturnsCategoryIcon() {
        BlogTag tag = new BlogTag();
        tag.setTagId(3);
        tag.setTagName("Java");

        Blog blog = blog("测试文章", 1);
        BlogCategory category = category(1, "/icons/java.png");

        when(blogTagMapper.selectByTagName("Java"))
                .thenReturn(tag);
        when(blogMapper.getBlogsPageByTagId(any(PageQueryUtil.class)))
                .thenReturn(List.of(blog));
        when(blogMapper.getTotalBlogsByTagId(any(PageQueryUtil.class)))
                .thenReturn(1);
        when(blogCategoryMapper.selectByCategoryIds(List.of(1)))
                .thenReturn(List.of(category));

        BlogServiceImpl service = new BlogServiceImpl(
                blogMapper,
                blogCategoryMapper,
                blogTagMapper,
                blogCommentMapper,
                blogTagRelationMapper
        );

        PageResult<BlogListVO> result =
                service.getBlogsPageByTag("Java", 1);

        assertNotNull(result);
        assertEquals(1, result.getTotalCount());
        assertEquals("/icons/java.png",
                result.getList().getFirst().getBlogCategoryIcon());

        ArgumentCaptor<PageQueryUtil> captor =
                ArgumentCaptor.forClass(PageQueryUtil.class);
        verify(blogMapper).getBlogsPageByTagId(captor.capture());
        assertEquals(3, captor.getValue().get("tagId"));
        assertEquals(9, captor.getValue().get("limit"));
    }

    @Test
    void categoryPageUsesResolvedCategoryId() {
        BlogCategory category = category(1, "/icons/java.png");
        Blog blog = blog("分类文章", 1);

        when(blogCategoryMapper.selectByCategoryName("Java"))
                .thenReturn(category);
        when(blogMapper.findBlogList(any(PageQueryUtil.class)))
                .thenReturn(List.of(blog));
        when(blogMapper.getTotalBlogs(any(PageQueryUtil.class)))
                .thenReturn(1);
        when(blogCategoryMapper.selectByCategoryIds(List.of(1)))
                .thenReturn(List.of(category));

        BlogServiceImpl service = new BlogServiceImpl(
                blogMapper,
                blogCategoryMapper,
                blogTagMapper,
                blogCommentMapper,
                blogTagRelationMapper
        );

        PageResult<BlogListVO> result =
                service.getBlogsPageByCategory("Java", 1);

        assertNotNull(result);
        assertEquals(1, result.getTotalCount());
        assertEquals("/icons/java.png",
                result.getList().getFirst().getBlogCategoryIcon());

        ArgumentCaptor<PageQueryUtil> captor =
                ArgumentCaptor.forClass(PageQueryUtil.class);
        verify(blogMapper).findBlogList(captor.capture());
        assertEquals(1, captor.getValue().get("blogCategoryId"));
        assertEquals(1, captor.getValue().get("blogStatus"));
    }

    @Test
    void searchPageUsesKeywordAndPageSizeNine() {
        Blog blog = blog("Spring Boot 教程", 1);

        when(blogMapper.findBlogList(any(PageQueryUtil.class)))
                .thenReturn(List.of(blog));
        when(blogMapper.getTotalBlogs(any(PageQueryUtil.class)))
                .thenReturn(1);
        when(blogCategoryMapper.selectByCategoryIds(List.of(1)))
                .thenReturn(List.of(category(1, "/icons/java.png")));

        BlogServiceImpl service = new BlogServiceImpl(
                blogMapper,
                blogCategoryMapper,
                blogTagMapper,
                blogCommentMapper,
                blogTagRelationMapper
        );

        PageResult<BlogListVO> result =
                service.getBlogsPageBySearch("Spring", 2);

        assertNotNull(result);
        assertEquals(1, result.getTotalCount());
        assertEquals("Spring Boot 教程",
                result.getList().getFirst().getBlogTitle());

        ArgumentCaptor<PageQueryUtil> captor =
                ArgumentCaptor.forClass(PageQueryUtil.class);
        verify(blogMapper).findBlogList(captor.capture());
        assertEquals("Spring", captor.getValue().get("keyword"));
        assertEquals(9, captor.getValue().get("limit"));
        assertEquals(9L, captor.getValue().get("start"));
    }

    @Test
    void detailIncludesApprovedCommentCount() {
        Blog blog = blog("详情文章", 1);
        blog.setBlogStatus((byte) 1);
        blog.setBlogViews(10L);

        when(blogMapper.selectByPrimaryKey(1L))
                .thenReturn(blog);
        when(blogMapper.incrementBlogViews(1L))
                .thenReturn(1);
        when(blogCategoryMapper.selectByPrimaryKey(1))
                .thenReturn(category(1, "/icons/java.png"));
        when(blogCommentMapper.getTotalBlogComments(
                any(PageQueryUtil.class)))
                .thenReturn(4);

        BlogServiceImpl service = new BlogServiceImpl(
                blogMapper,
                blogCategoryMapper,
                blogTagMapper,
                blogCommentMapper,
                blogTagRelationMapper
        );

        BlogDetailVO result = service.getBlogDetail(1L);

        assertNotNull(result);
        assertEquals(4, result.getCommentCount());
        assertEquals(11L, result.getBlogViews());

        ArgumentCaptor<PageQueryUtil> captor =
                ArgumentCaptor.forClass(PageQueryUtil.class);
        verify(blogCommentMapper).getTotalBlogComments(
                captor.capture()
        );
        assertEquals(1L, captor.getValue().get("blogId"));
        assertEquals(1, captor.getValue().get("commentStatus"));
    }

    private Blog blog(String title, int categoryId) {
        Blog blog = new Blog();
        blog.setBlogId(1L);
        blog.setBlogTitle(title);
        blog.setBlogCategoryId(categoryId);
        return blog;
    }

    private BlogCategory category(int id, String icon) {
        BlogCategory category = new BlogCategory();
        category.setCategoryId(id);
        category.setCategoryIcon(icon);
        return category;
    }
}
