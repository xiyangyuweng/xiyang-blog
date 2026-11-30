package com.xiyang.my_blog.service.impl;

import com.xiyang.my_blog.dao.BlogCommentMapper;
import com.xiyang.my_blog.entity.BlogComment;
import com.xiyang.my_blog.service.CommentService;
import com.xiyang.my_blog.util.PageQueryUtil;
import com.xiyang.my_blog.util.PageResult;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

// 评论业务实现，阶段 8 只处理公开评论提交。
@Service
public class CommentServiceImpl implements CommentService {

    // 注入 MyBatis 生成的评论 Mapper 代理。
    private final BlogCommentMapper blogCommentMapper;

    // 单一构造方法由 Spring 自动注入。
    public CommentServiceImpl(
            BlogCommentMapper blogCommentMapper) {
        this.blogCommentMapper = blogCommentMapper;
    }

    // 插入评论，空字段由 Mapper 的 insertSelective 自动忽略。
    @Override
    public Boolean addComment(BlogComment blogComment) {

        // 评论对象为空时无法写入数据库。
        if (blogComment == null) {
            return false;
        }

        // 插入成功至少影响一行，返回 true。
        return blogCommentMapper.insertSelective(blogComment) > 0;
    }

    // 后台分页查询评论。
    @Override
    public PageResult<BlogComment> getCommentsPage(
            PageQueryUtil pageUtil) {

        List<BlogComment> comments =
                blogCommentMapper.findBlogCommentList(pageUtil);
        int total =
                blogCommentMapper.getTotalBlogComments(pageUtil);

        return new PageResult<>(
                comments,
                total,
                pageUtil.getLimit(),
                pageUtil.getPage()
        );
    }

    // 查询未删除评论总数。
    @Override
    public int getTotalComments() {
        return blogCommentMapper.getTotalBlogComments(null);
    }

    // 批量审核评论。
    @Override
    public Boolean checkDone(Integer[] ids) {

        if (ids == null || ids.length == 0) {
            return false;
        }

        return blogCommentMapper.checkDone(ids) > 0;
    }

    // 批量软删除评论。
    @Override
    public Boolean deleteBatch(Integer[] ids) {

        if (ids == null || ids.length == 0) {
            return false;
        }

        return blogCommentMapper.deleteBatch(ids) > 0;
    }

    // 只有审核通过的评论才允许回复。
    @Override
    public Boolean reply(Long commentId, String replyBody) {

        if (commentId == null
                || commentId <= 0
                || !StringUtils.hasText(replyBody)) {
            return false;
        }

        BlogComment comment =
                blogCommentMapper.selectByPrimaryKey(commentId);

        if (comment == null
                || comment.getCommentStatus() == null
                || comment.getCommentStatus() != 1) {
            return false;
        }

        comment.setReplyBody(replyBody);
        comment.setReplyCreateTime(LocalDateTime.now());

        return blogCommentMapper
                .updateByPrimaryKeySelective(comment) > 0;
    }
}
