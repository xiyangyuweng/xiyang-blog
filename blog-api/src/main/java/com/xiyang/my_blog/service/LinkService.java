package com.xiyang.my_blog.service;

import com.xiyang.my_blog.entity.BlogLink;
import com.xiyang.my_blog.util.PageQueryUtil;
import com.xiyang.my_blog.util.PageResult;

import java.util.List;
import java.util.Map;

// 友情链接业务接口。
public interface LinkService {

    // 后台分页查询友情链接。
    PageResult<BlogLink> getBlogLinkPage(
            PageQueryUtil pageUtil
    );

    // 查询友情链接总数。
    int getTotalLinks();

    // 新增友情链接。
    Boolean saveLink(BlogLink link);

    // 根据 ID 查询友情链接。
    BlogLink selectById(Integer id);

    // 修改友情链接。
    Boolean updateLink(BlogLink link);

    // 批量删除友情链接。
    Boolean deleteBatch(Integer[] ids);

    // 按类别返回公开友情链接。
    Map<Byte, List<BlogLink>> getLinksForLinkPage();
}
