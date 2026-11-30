package com.xiyang.my_blog.controller.VO;

import lombok.Data;

// 侧边栏文章简略返回对象，只暴露 ID 和标题。
@Data
public class SimpleBlogListVO {

    // 文章 ID。
    private Long blogId;

    // 文章标题。
    private String blogTitle;
}