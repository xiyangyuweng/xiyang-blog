package com.xiyang.my_blog.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;

// 文章实体类，对应数据库 tb_blog 表。
@Data
@ToString(exclude = "blogContent")
public class Blog {

    // 文章 ID。
    private Long blogId;

    // 文章标题。
    private String blogTitle;

    // 文章自定义访问路径。
    private String blogSubUrl;

    // 文章封面图片。
    private String blogCoverImage;

    // 分类 ID。
    private Integer blogCategoryId;

    // 分类名称。
    private String blogCategoryName;

    // 标签名称，多个标签通常用逗号分隔。
    private String blogTags;

    // 发布状态，数据库中通常使用 tinyint。
    private Byte blogStatus;

    // 浏览量。
    private Long blogViews;

    // 是否允许评论。
    private Byte enableComment;

    // 是否已删除。
    private Byte isDeleted;

    // 创建时间，输出 JSON 时使用指定格式。
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    // 更新时间，输出 JSON 时使用指定格式。
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    // 文章正文，可能包含 Markdown 内容。
    private String blogContent;

    // 手动覆盖 Lombok ，保留去除首尾空格的行为。
    public void setBlogTitle(String blogTitle) {
        this.blogTitle = blogTitle == null ? null : blogTitle.trim();
    }

    // 去除自定义路径首尾空格。
    public void setBlogSubUrl(String blogSubUrl) {
        this.blogSubUrl = blogSubUrl == null ? null : blogSubUrl.trim();
    }

    // 去除封面地址首尾空格。
    public void setBlogCoverImage(String blogCoverImage) {
        this.blogCoverImage = blogCoverImage == null
                ? null
                : blogCoverImage.trim();
    }

    // 去除分类名称首尾空格。
    public void setBlogCategoryName(String blogCategoryName) {
        this.blogCategoryName = blogCategoryName == null
                ? null
                : blogCategoryName.trim();
    }

    // 去除标签内容首尾空格。
    public void setBlogTags(String blogTags) {
        this.blogTags = blogTags == null ? null : blogTags.trim();
    }

    // 去除文章正文首尾空格。
    public void setBlogContent(String blogContent) {
        this.blogContent = blogContent == null ? null : blogContent.trim();
    }
}