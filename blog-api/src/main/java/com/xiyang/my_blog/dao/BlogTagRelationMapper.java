package com.xiyang.my_blog.dao;

import com.xiyang.my_blog.entity.BlogTagRelation;

import org.apache.ibatis.annotations.Param;

import java.util.List;

// 文章标签关系数据库接口，阶段 7 只保留后续保存文章需要的方法。
public interface BlogTagRelationMapper {

    // 批量插入文章和标签的对应关系。
    int batchInsert(
            @Param("relationList")
            List<BlogTagRelation> relationList
    );

    // 删除指定文章的全部标签关系。
    int deleteByBlogId(
            @Param("blogId") Long blogId
    );

    // 查询待删除标签中仍然被文章使用的标签 ID。
    List<Long> selectDistinctTagIds(
            @Param("ids") Integer[] ids
    );
}
