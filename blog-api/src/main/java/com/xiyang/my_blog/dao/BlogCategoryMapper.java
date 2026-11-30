package com.xiyang.my_blog.dao;

import com.xiyang.my_blog.entity.BlogCategory;
import com.xiyang.my_blog.util.PageQueryUtil;
import org.apache.ibatis.annotations.Param;

import java.util.List;

// 分类数据库访问接口，公开分类查询。
public interface BlogCategoryMapper {

    // 查询全部未删除分类。
    List<BlogCategory> selectAllCategories();

    // 根据多个分类 ID 批量查询分类。
    List<BlogCategory> selectByCategoryIds(
            @Param("categoryIds") List<Integer> categoryIds
    );

    // 根据分类 ID 查询单个分类。
    BlogCategory selectByPrimaryKey(
            @Param("categoryId") Integer categoryId
    );

    //根据分类名字查询分类
    BlogCategory selectByCategoryName(
            @Param("categoryName") String categoryName
    );

    // 后台分页查询分类。
    List<BlogCategory> findCategoryList(
            PageQueryUtil pageUtil
    );

    // 查询未删除分类总数。
    int getTotalCategories(
            PageQueryUtil pageUtil
    );

    // 新增分类。
    int insertSelective(BlogCategory blogCategory);

    // 只更新非空分类字段。
    int updateByPrimaryKeySelective(
            BlogCategory blogCategory
    );

    // 批量软删除分类。
    int deleteBatch(
            @Param("ids") Integer[] ids
    );
}
