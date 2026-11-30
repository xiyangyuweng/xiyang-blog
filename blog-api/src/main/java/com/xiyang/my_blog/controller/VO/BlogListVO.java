//这个类是负责储存数据库中有关 blog表中需要展示的内容（表中有很多不用于展示的内容）


package com.xiyang.my_blog.controller.VO;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BlogListVO {

    private Long blogId;
    private String blogTitle;
    private String blogSubUrl;
    private String blogCoverImage;
    private Integer blogCategoryId;
    private String blogCategoryIcon;
    private String blogCategoryName;

// @JsonFormat 是保证传给前端是规范格式的数据和内容
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private  LocalDateTime createTime;
}