package com.xiyang.my_blog.service;

import com.xiyang.my_blog.controller.VO.BlogDetailVO;
import com.xiyang.my_blog.controller.VO.BlogListVO;
import com.xiyang.my_blog.controller.VO.SimpleBlogListVO;
import com.xiyang.my_blog.entity.Blog;
import com.xiyang.my_blog.util.PageQueryUtil;
import com.xiyang.my_blog.util.PageResult;

import java.util.List;

// 新版文章业务接口
public interface BlogService {

    // 新增文章并同步标签关系。
    String saveBlog(Blog blog);

    // 修改文章并重建标签关系。
    String updateBlog(Blog blog);

    // 后台分页查询文章。
    PageResult<Blog> getBlogsPage(PageQueryUtil pageUtil);

    // 根据 ID 查询完整文章。
    Blog getBlogById(Long blogId);

    // 软删除一篇文章。
    Boolean deleteBlog(Long blogId);

    // 查询首页文章分页数据。
    PageResult<BlogListVO> getBlogsForIndexPage(int page);

    // 查询全部文章总数。
    int getTotalBlogs();

    // 查询首页侧边栏文章。
    List<SimpleBlogListVO> getBlogListForIndexPage(int type);

    // 根据文章 ID 查询文章详情。
    BlogDetailVO getBlogDetail(Long blogId);

    // 根据标签名称分页查询文章。
    PageResult<BlogListVO> getBlogsPageByTag(
            String tagName,
            int page
    );

    // 根据分类名称分页查询文章。
    PageResult<BlogListVO> getBlogsPageByCategory(
            String categoryName,
            int page
    );

    // 根据搜索关键字分页查询文章。
    PageResult<BlogListVO> getBlogsPageBySearch(
            String keyword,
            int page
    );

    // 根据自定义路径查询文章详情。
    BlogDetailVO getBlogDetailBySubUrl(String subUrl);
}
