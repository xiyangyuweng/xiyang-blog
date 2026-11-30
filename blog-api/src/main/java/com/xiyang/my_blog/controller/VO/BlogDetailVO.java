//详情界面接口的返回对象


package com.xiyang.my_blog.controller.VO;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

// 新版文章详情返回对象，只暴露详情页需要的字段。
@Data
public class BlogDetailVO {

    // 文章 ID。
    private Long blogId;

    // 文章标题。
    private String blogTitle;

    // 分类 ID。
    private Integer blogCategoryId;

    // 已审核评论数量。
    private Integer commentCount;

    // 分类图标。
    private String blogCategoryIcon;

    // 分类名称。
    private String blogCategoryName;

    // 文章封面图片。
    private String blogCoverImage;

    // 文章浏览量。
    private Long blogViews;

    // 标签列表。
    private List<String> blogTags;

    // 文章正文，Service 会决定返回 Markdown 或 HTML。
    private String blogContent;

    // 是否允许评论。
    private Byte enableComment;

    // 创建时间，使用统一的 JSON 时间格式。
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
}
