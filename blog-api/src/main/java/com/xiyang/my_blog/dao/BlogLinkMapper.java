package com.xiyang.my_blog.dao;

import com.xiyang.my_blog.entity.BlogLink;
import com.xiyang.my_blog.util.PageQueryUtil;

import org.apache.ibatis.annotations.Param;

import java.util.List;

// 友情链接数据库访问接口。
public interface BlogLinkMapper {

    // 新增友情链接。
    int insertSelective(BlogLink blogLink);

    // 根据 ID 查询友情链接。
    BlogLink selectByPrimaryKey(
            @Param("linkId") Integer linkId
    );

    // 只更新非空友情链接字段。
    int updateByPrimaryKeySelective(BlogLink blogLink);

    // 查询未删除友情链接，可分页。
    List<BlogLink> findLinkList(PageQueryUtil pageUtil);

    // 查询未删除友情链接总数。
    int getTotalLinks(PageQueryUtil pageUtil);

    // 批量软删除友情链接。
    int deleteBatch(
            @Param("ids") Integer[] ids
    );
}
