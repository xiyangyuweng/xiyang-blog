package com.xiyang.my_blog.service;

import com.xiyang.my_blog.entity.BlogComment;
import com.xiyang.my_blog.util.PageQueryUtil;
import com.xiyang.my_blog.util.PageResult;

// 评论业务接口，阶段 8 只提供公开评论提交。
public interface CommentService {

    // 添加一条待审核评论，返回是否写入成功。
    Boolean addComment(BlogComment blogComment);

    // 后台分页查询评论。
    PageResult<BlogComment> getCommentsPage(
            PageQueryUtil pageUtil
    );

    // 查询评论总数。
    int getTotalComments();

    // 批量审核评论。
    Boolean checkDone(Integer[] ids);

    // 批量删除评论。
    Boolean deleteBatch(Integer[] ids);

    // 回复一条已经审核通过的评论。
    Boolean reply(Long commentId, String replyBody);
}
