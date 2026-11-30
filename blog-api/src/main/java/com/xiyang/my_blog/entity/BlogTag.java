//保存文章标签


package com.xiyang.my_blog.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

// 标签实体，对应数据库 tb_blog_tag 表。
@Data
public class BlogTag {

    // 标签 ID。
    private Integer tagId;

    // 标签名称。
    private String tagName;

    // 是否已删除。
    private Byte isDeleted;

    // 创建时间，使用统一的 JSON 时间格式。
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    // 手动覆盖 Lombok 的 setter，保留去除首尾空格的行为。
    public void setTagName(String tagName) {
        this.tagName = tagName == null
                ? null
                : tagName.trim();
    }
}