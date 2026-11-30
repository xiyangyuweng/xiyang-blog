package com.xiyang.my_blog.service;

import com.xiyang.my_blog.entity.BlogCategory;
import com.xiyang.my_blog.util.PageQueryUtil;
import com.xiyang.my_blog.util.PageResult;

import java.util.List;

// 分类业务接口，公开分类查询。
public interface CategoryService {

    // 查询全部未删除分类。
    List<BlogCategory> getAllCategories();

    // 后台分页查询分类。
    PageResult<BlogCategory> getBlogCategoryPage(
            PageQueryUtil pageUtil
    );

    // 查询未删除分类总数。
    int getTotalCategories();

    // 新增分类。
    Boolean saveCategory(
            String categoryName,
            String categoryIcon
    );

    // 修改分类名称和图标。
    Boolean updateCategory(
            Integer categoryId,
            String categoryName,
            String categoryIcon
    );

    // 批量删除分类，文章会移动到默认分类。
    Boolean deleteBatch(Integer[] ids);
}
