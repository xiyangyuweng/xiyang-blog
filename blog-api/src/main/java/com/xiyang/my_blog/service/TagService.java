package com.xiyang.my_blog.service;

import com.xiyang.my_blog.entity.BlogTag;
import com.xiyang.my_blog.entity.BlogTagCount;
import com.xiyang.my_blog.util.PageQueryUtil;
import com.xiyang.my_blog.util.PageResult;

import java.util.List;

// 标签业务接口，阶段 7 只提供公开热门标签查询。
public interface TagService {

    // 查询标签及关联文章数量。
    List<BlogTagCount> getBlogTagCountForIndex();

    // 后台分页查询标签。
    PageResult<BlogTag> getBlogTagPage(PageQueryUtil pageUtil);

    // 查询未删除标签总数。
    int getTotalTags();

    // 新增标签。
    Boolean saveTag(String tagName);

    // 批量删除没有文章关联的标签。
    Boolean deleteBatch(Integer[] ids);
}
