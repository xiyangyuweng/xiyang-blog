package com.xiyang.my_blog.dao;

import com.xiyang.my_blog.entity.BlogComment;
import com.xiyang.my_blog.util.PageQueryUtil;

import java.util.List;

// 评论数据库访问接口，阶段 8 只包含公开评论功能需要的方法。
public interface BlogCommentMapper {

    // 插入评论，未传字段不参与 SQL，评论状态和创建时间使用数据库默认值。
    int insertSelective(BlogComment blogComment);

    // 分页查询评论，可按文章 ID 和审核状态过滤。
    List<BlogComment> findBlogCommentList(PageQueryUtil pageUtil);

    // 查询符合条件的评论总数。
    int getTotalBlogComments(PageQueryUtil pageUtil);

    // 根据评论 ID 查询单条评论。
    BlogComment selectByPrimaryKey(Long commentId);

    // 只更新非空评论字段。
    int updateByPrimaryKeySelective(BlogComment blogComment);

    // 批量把待审核评论改为审核通过。
    int checkDone(Integer[] ids);

    // 批量软删除评论。
    int deleteBatch(Integer[] ids);
}
