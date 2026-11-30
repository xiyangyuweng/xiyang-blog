package com.xiyang.my_blog.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

// 友情链接实体，对应数据库 tb_link 表。
@Data
public class BlogLink {

    // 友情链接 ID。
    private Integer linkId;

    // 链接类别，0 友链，1 推荐，2 个人网站。
    private Byte linkType;

    // 网站名称。
    private String linkName;

    // 网站地址。
    private String linkUrl;

    // 网站描述。
    private String linkDescription;

    // 排序值。
    private Integer linkRank;

    // 是否已删除。
    private Byte isDeleted;

    // 创建时间。
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    // 手动覆盖 Lombok 的 setter，保留去除首尾空格的行为。
    public void setLinkName(String linkName) {
        this.linkName = linkName == null
                ? null
                : linkName.trim();
    }

    // 去除网站地址首尾空格。
    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl == null
                ? null
                : linkUrl.trim();
    }

    // 去除网站描述首尾空格。
    public void setLinkDescription(String linkDescription) {
        this.linkDescription = linkDescription == null
                ? null
                : linkDescription.trim();
    }
}
