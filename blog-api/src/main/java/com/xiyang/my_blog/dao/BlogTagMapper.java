//烦死了，有ai辅助都烦死了，一条条需求都要从sql修到control，真是烦，看一眼就知道这些类要干什么了，又还是要看一眼


package com.xiyang.my_blog.dao;

import com.xiyang.my_blog.entity.BlogTag;
import com.xiyang.my_blog.entity.BlogTagCount;
import com.xiyang.my_blog.util.PageQueryUtil;
import org.apache.ibatis.annotations.Param;

import java.util.List;

// 标签数据库访问接口，公开标签查询。
public interface BlogTagMapper {

    // 插入标签，并回填数据库生成的标签 ID。
    int insertSelective(BlogTag blogTag);

    // 根据标签名称查询未删除标签。
    BlogTag selectByTagName(
            @Param("tagName") String tagName
    );

    // 查询标签及关联文章数量。
    List<BlogTagCount> getTagCount();

    // 后台分页查询标签。
    List<BlogTag> findTagList(PageQueryUtil pageUtil);

    // 查询未删除标签总数。
    int getTotalTags(PageQueryUtil pageUtil);

    // 批量软删除标签。
    int deleteBatch(
            @Param("ids") Integer[] ids
    );
}
