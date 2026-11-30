package com.xiyang.my_blog.entity;

import lombok.Data;

// 标签文章数量统计对象，用于热门标签展示。
@Data
public class BlogTagCount {

    // 标签 ID。
    private Integer tagId;

    // 标签名称。
    private String tagName;

    // 使用该标签的文章数量。
    private Integer tagCount;
}
