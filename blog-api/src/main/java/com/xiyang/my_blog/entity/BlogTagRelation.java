//文章和标签的多对多关系



package com.xiyang.my_blog.entity;

import lombok.Data;

import java.util.Date;

// 文章与标签关系实体，对应 tb_blog_tag_relation 表。
@Data
public class BlogTagRelation {

    // 关系主键。
    private Long relationId;

    // 文章 ID。
    private Long blogId;

    // 标签 ID。
    private Integer tagId;

    // 关系创建时间。
    private Date createTime;
}