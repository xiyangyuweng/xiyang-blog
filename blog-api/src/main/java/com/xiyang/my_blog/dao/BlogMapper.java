package com.xiyang.my_blog.dao;

import com.xiyang.my_blog.entity.Blog;
import com.xiyang.my_blog.util.PageQueryUtil;
import org.apache.ibatis.annotations.Param;

import java.util.List;

// 新版文章数据库访问接口，公开列表
public interface BlogMapper {


    //用来给我解惑的：这些方法会在对应的xml方法里出现，然后这些方法在service层通过构造调用
    // 分页查询文章列表。
    List<Blog> findBlogList(PageQueryUtil pageUtil);

    // 查询符合条件的文章总数。
    int getTotalBlogs(PageQueryUtil pageUtil);

    // 查询最新文章或热门文章，例如首页侧边栏。
    List<Blog> findBlogListByType(
            @Param("type") int type,
            @Param("limit") int limit
    );

    // 根据文章 ID 查询完整文章，包括正文。
    Blog selectByPrimaryKey(
            @Param("blogId") Long blogId
    );

    // 增加一次文章浏览量。
    int incrementBlogViews(
            @Param("blogId") Long blogId
    );

    // 根据标签 ID 分页查询文章。
    List<Blog> getBlogsPageByTagId(
            PageQueryUtil pageUtil
    );

    // 根据标签 ID 查询文章总数。
    int getTotalBlogsByTagId(
            PageQueryUtil pageUtil
    );

    // 插入文章，并回填数据库生成的文章 ID。
    int insertSelective(Blog blog);

    // 只更新非空文章字段。
    int updateByPrimaryKeySelective(Blog blog);

    // 根据自定义路径查询已存在文章。
    Blog selectBySubUrl(
            @Param("subUrl") String subUrl
    );

    // 软删除一篇文章。
    int deleteByPrimaryKey(
            @Param("blogId") Long blogId
    );

    // 分类改名或删除时同步文章中的冗余分类信息。
    int updateBlogCategorys(
            @Param("categoryName") String categoryName,
            @Param("categoryId") Integer categoryId,
            @Param("ids") Integer[] ids
    );
}
