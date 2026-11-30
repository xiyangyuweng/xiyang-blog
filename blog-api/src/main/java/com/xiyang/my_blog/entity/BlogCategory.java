//保存文章分类


package com.xiyang.my_blog.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

// 文章分类实体，对应数据库 tb_blog_category 表。
@Data
public class BlogCategory {

    // 分类 ID。
    private Integer categoryId;

    // 分类名称。
    private String categoryName;

    // 分类图标地址。
    private String categoryIcon;

    // 分类排序值，数值越大通常越靠前。
    private Integer categoryRank;

    // 是否已删除。
    private Byte isDeleted;

    // 创建时间，使用统一的 JSON 时间格式。
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    // 手动覆盖 Lombok 生成的 setter，保留去除首尾空格的行为。
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName == null
                ? null
                : categoryName.trim();
    }

    // 去除分类图标地址首尾空格。
    public void setCategoryIcon(String categoryIcon) {
        this.categoryIcon = categoryIcon == null
                ? null
                : categoryIcon.trim();
    }
}