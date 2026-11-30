package com.xiyang.my_blog.service.impl;

import com.xiyang.my_blog.dao.BlogTagMapper;
import com.xiyang.my_blog.dao.BlogTagRelationMapper;
import com.xiyang.my_blog.entity.BlogTag;
import com.xiyang.my_blog.entity.BlogTagCount;
import com.xiyang.my_blog.service.TagService;
import com.xiyang.my_blog.util.PageQueryUtil;
import com.xiyang.my_blog.util.PageResult;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;

// 标签业务实现，查询热门标签。
@Service
public class TagServiceImpl implements TagService {

    // 注入 MyBatis 生成的 BlogTagMapper 代理。
    private final BlogTagMapper blogTagMapper;

    // 用于删除标签前检查文章关联。
    private final BlogTagRelationMapper blogTagRelationMapper;

    // 单一构造方法由 Spring 自动注入。
    public TagServiceImpl(
            BlogTagMapper blogTagMapper,
            BlogTagRelationMapper blogTagRelationMapper) {
        this.blogTagMapper = blogTagMapper;
        this.blogTagRelationMapper = blogTagRelationMapper;
    }

    // 查询标签及关联文章数量。
    @Override
    public List<BlogTagCount> getBlogTagCountForIndex() {
        return blogTagMapper.getTagCount();
    }

    // 后台分页查询标签。
    @Override
    public PageResult<BlogTag> getBlogTagPage(
            PageQueryUtil pageUtil) {

        List<BlogTag> tags =
                blogTagMapper.findTagList(pageUtil);
        int total = blogTagMapper.getTotalTags(pageUtil);

        return new PageResult<>(
                tags,
                total,
                pageUtil.getLimit(),
                pageUtil.getPage()
        );
    }

    // 查询未删除标签总数。
    @Override
    public int getTotalTags() {
        return blogTagMapper
                .findTagList(null)
                .size();
    }

    // 标签名称不重复时新增标签。
    @Override
    public Boolean saveTag(String tagName) {

        if (!StringUtils.hasText(tagName)) {
            return false;
        }

        String normalizedName = tagName.trim();

        if (blogTagMapper.selectByTagName(
                normalizedName) != null) {
            return false;
        }

        BlogTag tag = new BlogTag();
        tag.setTagName(normalizedName);

        return blogTagMapper.insertSelective(tag) > 0;
    }

    // 标签仍被文章使用时拒绝删除。
    @Override
    public Boolean deleteBatch(Integer[] ids) {

        if (ids == null || ids.length == 0) {
            return false;
        }

        List<Long> usedTagIds =
                blogTagRelationMapper.selectDistinctTagIds(ids);

        if (!CollectionUtils.isEmpty(usedTagIds)) {
            return false;
        }

        return blogTagMapper.deleteBatch(ids) > 0;
    }
}
