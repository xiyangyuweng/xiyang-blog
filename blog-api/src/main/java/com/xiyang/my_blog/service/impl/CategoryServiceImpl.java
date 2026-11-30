package com.xiyang.my_blog.service.impl;

import com.xiyang.my_blog.dao.BlogCategoryMapper;
import com.xiyang.my_blog.dao.BlogMapper;
import com.xiyang.my_blog.entity.BlogCategory;
import com.xiyang.my_blog.service.CategoryService;
import com.xiyang.my_blog.util.PageQueryUtil;
import com.xiyang.my_blog.util.PageResult;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

// 分类业务实现，公开分类查询。
@Service
public class CategoryServiceImpl implements CategoryService {

    // 注入 MyBatis 生成的分类 Mapper 代理。
    private final BlogCategoryMapper blogCategoryMapper;

    // 用于分类改名或删除时同步文章冗余字段。
    private final BlogMapper blogMapper;

    // 单一构造方法由 Spring 自动注入。
    public CategoryServiceImpl(
            BlogCategoryMapper blogCategoryMapper,
            BlogMapper blogMapper) {
        this.blogCategoryMapper = blogCategoryMapper;
        this.blogMapper = blogMapper;
    }

    // 查询全部未删除分类。
    @Override
    public List<BlogCategory> getAllCategories() {
        return blogCategoryMapper.selectAllCategories();
    }

    // 后台分页查询分类。
    @Override
    public PageResult<BlogCategory> getBlogCategoryPage(
            PageQueryUtil pageUtil) {

        List<BlogCategory> categories =
                blogCategoryMapper.findCategoryList(pageUtil);
        int total =
                blogCategoryMapper.getTotalCategories(pageUtil);

        return new PageResult<>(
                categories,
                total,
                pageUtil.getLimit(),
                pageUtil.getPage()
        );
    }

    // 查询未删除分类总数。
    @Override
    public int getTotalCategories() {

        List<BlogCategory> categories =
                blogCategoryMapper.selectAllCategories();

        return categories == null ? 0 : categories.size();
    }

    // 分类名称不重复时新增分类。
    @Override
    public Boolean saveCategory(
            String categoryName,
            String categoryIcon) {

        if (!StringUtils.hasText(categoryName)
                || !StringUtils.hasText(categoryIcon)) {
            return false;
        }

        String normalizedName = categoryName.trim();

        if (blogCategoryMapper.selectByCategoryName(
                normalizedName) != null) {
            return false;
        }

        BlogCategory category = new BlogCategory();
        category.setCategoryName(normalizedName);
        category.setCategoryIcon(categoryIcon);

        return blogCategoryMapper.insertSelective(category) > 0;
    }

    // 修改分类时同步更新文章中的冗余分类名称。
    @Override
    @Transactional
    public Boolean updateCategory(
            Integer categoryId,
            String categoryName,
            String categoryIcon) {

        if (categoryId == null
                || categoryId <= 0
                || !StringUtils.hasText(categoryName)
                || !StringUtils.hasText(categoryIcon)) {
            return false;
        }

        BlogCategory category =
                blogCategoryMapper.selectByPrimaryKey(categoryId);

        if (category == null) {
            return false;
        }

        String normalizedName = categoryName.trim();
        BlogCategory sameNameCategory =
                blogCategoryMapper.selectByCategoryName(
                        normalizedName
                );

        if (sameNameCategory != null
                && !categoryId.equals(
                sameNameCategory.getCategoryId())) {
            return false;
        }

        category.setCategoryName(normalizedName);
        category.setCategoryIcon(categoryIcon);

        blogMapper.updateBlogCategorys(
                normalizedName,
                categoryId,
                new Integer[]{categoryId}
        );

        return blogCategoryMapper
                .updateByPrimaryKeySelective(category) > 0;
    }

    // 删除分类前，把关联文章移动到默认分类。
    @Override
    @Transactional
    public Boolean deleteBatch(Integer[] ids) {

        if (ids == null || ids.length == 0) {
            return false;
        }

        blogMapper.updateBlogCategorys(
                "默认分类",
                0,
                ids
        );

        return blogCategoryMapper.deleteBatch(ids) > 0;
    }
}
