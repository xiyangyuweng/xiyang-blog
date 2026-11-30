package com.xiyang.my_blog.service.impl;

import com.xiyang.my_blog.dao.BlogLinkMapper;
import com.xiyang.my_blog.entity.BlogLink;
import com.xiyang.my_blog.service.LinkService;
import com.xiyang.my_blog.util.PageQueryUtil;
import com.xiyang.my_blog.util.PageResult;

import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// 友情链接业务实现。
@Service
public class LinkServiceImpl implements LinkService {

    // 友情链接 Mapper。
    private final BlogLinkMapper blogLinkMapper;

    // 单一构造方法由 Spring 自动注入。
    public LinkServiceImpl(
            BlogLinkMapper blogLinkMapper) {
        this.blogLinkMapper = blogLinkMapper;
    }

    // 后台分页查询友情链接。
    @Override
    public PageResult<BlogLink> getBlogLinkPage(
            PageQueryUtil pageUtil) {

        List<BlogLink> links =
                blogLinkMapper.findLinkList(pageUtil);
        int total =
                blogLinkMapper.getTotalLinks(pageUtil);

        return new PageResult<>(
                links,
                total,
                pageUtil.getLimit(),
                pageUtil.getPage()
        );
    }

    // 查询友情链接总数。
    @Override
    public int getTotalLinks() {
        return blogLinkMapper.getTotalLinks(null);
    }

    // 新增友情链接。
    @Override
    public Boolean saveLink(BlogLink link) {

        if (link == null) {
            return false;
        }

        return blogLinkMapper.insertSelective(link) > 0;
    }

    // 根据 ID 查询友情链接。
    @Override
    public BlogLink selectById(Integer id) {

        if (id == null || id <= 0) {
            return null;
        }

        return blogLinkMapper.selectByPrimaryKey(id);
    }

    // 修改友情链接。
    @Override
    public Boolean updateLink(BlogLink link) {

        if (link == null
                || link.getLinkId() == null
                || link.getLinkId() <= 0) {
            return false;
        }

        return blogLinkMapper
                .updateByPrimaryKeySelective(link) > 0;
    }

    // 批量删除友情链接。
    @Override
    public Boolean deleteBatch(Integer[] ids) {

        if (ids == null || ids.length == 0) {
            return false;
        }

        return blogLinkMapper.deleteBatch(ids) > 0;
    }

    // 按链接类别分组供公开页面使用。
    @Override
    public Map<Byte, List<BlogLink>> getLinksForLinkPage() {

        List<BlogLink> links =
                blogLinkMapper.findLinkList(null);

        if (CollectionUtils.isEmpty(links)) {
            return new LinkedHashMap<>();
        }

        return links.stream().collect(
                Collectors.groupingBy(
                        BlogLink::getLinkType,
                        LinkedHashMap::new,
                        Collectors.toList()
                )
        );
    }
}
