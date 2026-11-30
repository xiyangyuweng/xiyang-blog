package com.xiyang.my_blog.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

// 文章评论实体类，对应数据库 tb_blog_comment 表。
@Data
public class BlogComment {

    // 评论 ID。
    private Long commentId;

    // 所属文章 ID。
    private Long blogId;

    // 评论者名称。
    private String commentator;

    // 评论者邮箱。
    private String email;

    // 评论者网站地址。
    private String websiteUrl;

    // 评论内容。
    private String commentBody;

    // 评论提交时间，使用统一的 JSON 时间格式。
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime commentCreateTime;

    // 评论者 IP 地址。
    private String commentatorIp;

    // 博主回复内容。
    private String replyBody;

    // 博主回复时间，使用统一的 JSON 时间格式。
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime replyCreateTime;

    // 审核状态，0 表示未审核，1 表示审核通过。
    private Byte commentStatus;

    // 是否已删除。
    private Byte isDeleted;

    // 手动覆盖 Lombok 生成的 setter，保留去除首尾空格的行为。
    public void setCommentator(String commentator) {
        this.commentator = commentator == null
                ? null
                : commentator.trim();
    }

    // 去除评论者邮箱首尾空格。
    public void setEmail(String email) {
        this.email = email == null
                ? null
                : email.trim();
    }

    // 去除评论者网站地址首尾空格。
    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl == null
                ? null
                : websiteUrl.trim();
    }

    // 去除评论内容首尾空格。
    public void setCommentBody(String commentBody) {
        this.commentBody = commentBody == null
                ? null
                : commentBody.trim();
    }

    // 去除评论者 IP 地址首尾空格。
    public void setCommentatorIp(String commentatorIp) {
        this.commentatorIp = commentatorIp == null
                ? null
                : commentatorIp.trim();
    }

    // 去除博主回复内容首尾空格。
    public void setReplyBody(String replyBody) {
        this.replyBody = replyBody == null
                ? null
                : replyBody.trim();
    }
}