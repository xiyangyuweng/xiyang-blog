package com.xiyang.my_blog.service.impl;

import com.xiyang.my_blog.controller.VO.BlogDetailVO;
import com.xiyang.my_blog.controller.VO.BlogListVO;
import com.xiyang.my_blog.controller.VO.SimpleBlogListVO;
import com.xiyang.my_blog.dao.BlogCommentMapper;
import com.xiyang.my_blog.dao.BlogMapper;
import com.xiyang.my_blog.dao.BlogTagRelationMapper;
import com.xiyang.my_blog.entity.Blog;
import com.xiyang.my_blog.entity.BlogTagRelation;
import com.xiyang.my_blog.service.BlogService;
import com.xiyang.my_blog.util.MarkDownUtil;
import com.xiyang.my_blog.util.PageQueryUtil;
import com.xiyang.my_blog.util.PageResult;
import com.xiyang.my_blog.dao.BlogCategoryMapper;
import com.xiyang.my_blog.dao.BlogTagMapper;
import com.xiyang.my_blog.entity.BlogCategory;
import com.xiyang.my_blog.entity.BlogTag;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// 新版文章业务实现，处理公开文章、详情、分类、标签和搜索。
@Service
public class BlogServiceImpl implements BlogService {

    // 首页侧边栏最多查询 9 篇文章。
    private static final int SIDEBAR_LIMIT = 9;

    // 分类、标签和搜索列表每页显示 9 条。
    private static final int LIST_PAGE_SIZE = 9;

    // 默认分类名称。
    private static final String DEFAULT_CATEGORY_NAME = "默认分类";

    // MyBatis生成的依赖注入，是这个BlogMapper
    private final BlogMapper blogMapper;

    // 用于分类名称转换和分类图标查询。
    private final BlogCategoryMapper blogCategoryMapper;

    // 用于标签名称转换。
    private final BlogTagMapper blogTagMapper;

    // 用于查询文章已审核评论数量。
    private final BlogCommentMapper blogCommentMapper;

    // 用于维护文章和标签的关联关系。
    private final BlogTagRelationMapper blogTagRelationMapper;

    // 单一构造方法不需要额外添加 @Autowired。
    public BlogServiceImpl(
            BlogMapper blogMapper,
            BlogCategoryMapper blogCategoryMapper,
            BlogTagMapper blogTagMapper,
            BlogCommentMapper blogCommentMapper,
            BlogTagRelationMapper blogTagRelationMapper) {

        this.blogMapper = blogMapper;
        this.blogCategoryMapper = blogCategoryMapper;
        this.blogTagMapper = blogTagMapper;
        this.blogCommentMapper = blogCommentMapper;
        this.blogTagRelationMapper = blogTagRelationMapper;
    }

    // 新增文章，并在同一个事务内创建标签关系。
    @Override
    @Transactional
    public String saveBlog(Blog blog) {

        String categoryError = applyCategoryName(blog);

        if (categoryError != null) {
            return categoryError;
        }

        LocalDateTime now = LocalDateTime.now();
        blog.setBlogId(null);
        blog.setBlogSubUrl(normalizeSubUrl(blog.getBlogSubUrl()));
        blog.setBlogViews(0L);
        blog.setIsDeleted((byte) 0);
        blog.setCreateTime(now);
        blog.setUpdateTime(now);

        if (blogMapper.insertSelective(blog) <= 0) {
            return "文章保存失败";
        }

        replaceTagRelations(blog);
        return "success";
    }

    // 修改文章，并重建当前文章的标签关系。
    @Override
    @Transactional
    public String updateBlog(Blog blog) {

        if (blog == null
                || blog.getBlogId() == null
                || blog.getBlogId() <= 0) {
            return "文章 ID 不合法";
        }

        Blog existing = blogMapper.selectByPrimaryKey(
                blog.getBlogId()
        );

        if (existing == null) {
            return "文章不存在";
        }

        String categoryError = applyCategoryName(blog);

        if (categoryError != null) {
            return categoryError;
        }

        existing.setBlogTitle(blog.getBlogTitle());
        existing.setBlogSubUrl(
                normalizeSubUrl(blog.getBlogSubUrl())
        );
        existing.setBlogCoverImage(blog.getBlogCoverImage());
        existing.setBlogCategoryId(blog.getBlogCategoryId());
        existing.setBlogCategoryName(blog.getBlogCategoryName());
        existing.setBlogTags(blog.getBlogTags());
        existing.setBlogStatus(blog.getBlogStatus());
        existing.setEnableComment(blog.getEnableComment());
        existing.setBlogContent(blog.getBlogContent());
        existing.setUpdateTime(LocalDateTime.now());

        if (blogMapper.updateByPrimaryKeySelective(existing) <= 0) {
            return "文章修改失败";
        }

        replaceTagRelations(existing);
        return "success";
    }

    // 后台分页查询文章。
    @Override
    public PageResult<Blog> getBlogsPage(
            PageQueryUtil pageUtil) {

        List<Blog> blogs = blogMapper.findBlogList(pageUtil);
        int total = blogMapper.getTotalBlogs(pageUtil);

        return new PageResult<>(
                blogs,
                total,
                pageUtil.getLimit(),
                pageUtil.getPage()
        );
    }

    // 根据文章 ID 查询完整文章。
    @Override
    public Blog getBlogById(Long blogId) {

        if (blogId == null || blogId <= 0) {
            return null;
        }

        return blogMapper.selectByPrimaryKey(blogId);
    }

    // 软删除文章。
    @Override
    public Boolean deleteBlog(Long blogId) {

        if (blogId == null || blogId <= 0) {
            return false;
        }

        return blogMapper.deleteByPrimaryKey(blogId) > 0;
    }



    // 查询首页文章分页数据。
    @Override
    public PageResult<BlogListVO> getBlogsForIndexPage(int page) {

        // 准备文章列表查询条件。
        Map<String, Object> params = new HashMap<>();

        // 设置当前页码。
        params.put("page", page);

        // 首页每页显示 8 条。
        params.put("limit", 8);

        // 只查询已发布文章。
        params.put("blogStatus", 1);

        // 创建分页查询参数。
        PageQueryUtil pageUtil = new PageQueryUtil(params);

        // 调用 BlogMapper 查询当前页文章。
        List<Blog> blogList = blogMapper.findBlogList(pageUtil);

        // 查询符合条件的文章总数。
        int total = blogMapper.getTotalBlogs(pageUtil);

        // 把 Blog 实体转换成 BlogListVO。
        List<BlogListVO> blogListVOS =
                convertToBlogListVOList(blogList);

        // 返回带泛型的分页结果。
        return new PageResult<>(
                blogListVOS,
                total,
                pageUtil.getLimit(),
                pageUtil.getPage()
        );
    }

    // 查询全部未删除文章总数。
    @Override
    public int getTotalBlogs() {

        // 总数查询仍然需要构造 Mapper 参数对象。
        Map<String, Object> params = new HashMap<>();

        // 这两个值会被 count SQL 忽略，仅用于通过参数校验。
        params.put("page", 1);
        params.put("limit", 1);

        // 创建计数查询参数。
        PageQueryUtil pageUtil = new PageQueryUtil(params);

        // 执行 count SQL。
        return blogMapper.getTotalBlogs(pageUtil);
    }

    // 查询首页侧边栏最新文章或热门文章。
    @Override
    public List<SimpleBlogListVO> getBlogListForIndexPage(int type) {

        // 只接受热门文章或最新文章类型。
        if (type != 0 && type != 1) {
            throw new IllegalArgumentException(
                    "type 只能是 0 或 1"
            );
        }

        // type=0 查询热门文章，type=1 查询最新文章。
        List<Blog> blogs = blogMapper.findBlogListByType(
                type,
                SIDEBAR_LIMIT
        );

        // 没有查询到文章时返回空列表。
        if (CollectionUtils.isEmpty(blogs)) {
            return new ArrayList<>();
        }

        List<SimpleBlogListVO> result = new ArrayList<>();

        for (Blog blog : blogs) {

            // 创建侧边栏简略对象。
            SimpleBlogListVO simpleBlogListVO =
                    new SimpleBlogListVO();

            // 复制 blogId 和 blogTitle。
            BeanUtils.copyProperties(
                    blog,
                    simpleBlogListVO
            );

            result.add(simpleBlogListVO);
        }

        return result;
    }

    // 根据文章 ID 查询基础详情。
    @Override
    public BlogDetailVO getBlogDetail(Long blogId) {

        // 非法 ID 直接返回空结果。
        if (blogId == null || blogId <= 0) {
            return null;
        }

        // 查询完整文章，包括正文。
        Blog blog = blogMapper.selectByPrimaryKey(blogId);

        // 文章不存在或未发布时返回空结果。
        if (blog == null
                || blog.getBlogStatus() == null
                || blog.getBlogStatus() != 1) {
            return null;
        }

        // 使用数据库表达式原子增加浏览量。
        int updatedRows =
                blogMapper.incrementBlogViews(blogId);

        // 更新成功时同步当前响应中的浏览量。
        if (updatedRows > 0) {
            long currentViews = blog.getBlogViews() == null
                    ? 0L
                    : blog.getBlogViews();

            blog.setBlogViews(currentViews + 1);
        }

        return buildBlogDetail(blog);
    }

    // 根据自定义文章路径查询详情。
    @Override
    public BlogDetailVO getBlogDetailBySubUrl(String subUrl) {

        if (!StringUtils.hasText(subUrl)) {
            return null;
        }

        Blog blog = blogMapper.selectBySubUrl(subUrl.trim());

        if (blog == null
                || blog.getBlogStatus() == null
                || blog.getBlogStatus() != 1) {
            return null;
        }

        int updatedRows = blogMapper.incrementBlogViews(
                blog.getBlogId()
        );

        if (updatedRows > 0) {
            long currentViews = blog.getBlogViews() == null
                    ? 0L
                    : blog.getBlogViews();

            blog.setBlogViews(currentViews + 1);
        }

        return buildBlogDetail(blog);
    }

    // 根据标签名称分页查询文章。
    @Override
    public PageResult<BlogListVO> getBlogsPageByTag(
            String tagName,
            int page) {

        // 标签名称不能为空。
        if (!StringUtils.hasText(tagName)) {
            return null;
        }

        // 先根据名称查询标签。
        BlogTag tag = blogTagMapper.selectByTagName(
                tagName.trim()
        );

        // 标签不存在时返回空结果。
        if (tag == null) {
            return null;
        }

        // 准备标签文章分页参数。
        Map<String, Object> params = new HashMap<>();
        params.put("page", page);
        params.put("limit", LIST_PAGE_SIZE);
        params.put("tagId", tag.getTagId());

        PageQueryUtil pageUtil = new PageQueryUtil(params);

        // 查询标签文章列表和总数。
        List<Blog> blogList =
                blogMapper.getBlogsPageByTagId(pageUtil);
        int total =
                blogMapper.getTotalBlogsByTagId(pageUtil);

        return buildPageResult(blogList, total, pageUtil);
    }

    // 根据分类名称分页查询文章。
    @Override
    public PageResult<BlogListVO> getBlogsPageByCategory(
            String categoryName,
            int page) {

        // 分类名称不能为空。
        if (!StringUtils.hasText(categoryName)) {
            return null;
        }

        String normalizedCategoryName = categoryName.trim();

        // 先根据名称查询分类。
        BlogCategory category =
                blogCategoryMapper.selectByCategoryName(
                        normalizedCategoryName
                );

        // 数据库中不存在记录时保留默认分类的逻辑。
        if (category == null
                && DEFAULT_CATEGORY_NAME.equals(
                        normalizedCategoryName)) {

            category = new BlogCategory();
            category.setCategoryId(0);
            category.setCategoryName(DEFAULT_CATEGORY_NAME);
        }

        // 分类不存在时返回空结果。
        if (category == null) {
            return null;
        }

        // 准备分类文章分页参数。
        Map<String, Object> params = new HashMap<>();
        params.put("page", page);
        params.put("limit", LIST_PAGE_SIZE);
        params.put("blogCategoryId", category.getCategoryId());
        params.put("blogStatus", 1);

        PageQueryUtil pageUtil = new PageQueryUtil(params);

        // 查询分类文章列表和总数。
        List<Blog> blogList =
                blogMapper.findBlogList(pageUtil);
        int total =
                blogMapper.getTotalBlogs(pageUtil);

        return buildPageResult(blogList, total, pageUtil);
    }

    // 根据关键字分页搜索文章。
    @Override
    public PageResult<BlogListVO> getBlogsPageBySearch(
            String keyword,
            int page) {

        // 搜索关键字不能为空。
        if (!StringUtils.hasText(keyword)) {
            return null;
        }

        // 准备搜索分页参数。
        Map<String, Object> params = new HashMap<>();
        params.put("page", page);
        params.put("limit", LIST_PAGE_SIZE);
        params.put("keyword", keyword.trim());
        params.put("blogStatus", 1);

        PageQueryUtil pageUtil = new PageQueryUtil(params);

        // 查询搜索结果和总数。
        List<Blog> blogList =
                blogMapper.findBlogList(pageUtil);
        int total =
                blogMapper.getTotalBlogs(pageUtil);

        return buildPageResult(blogList, total, pageUtil);
    }

    // 统一构建文章列表分页结果。
    private PageResult<BlogListVO> buildPageResult(
            List<Blog> blogList,
            int total,
            PageQueryUtil pageUtil) {

        return new PageResult<>(
                convertToBlogListVOList(blogList),
                total,
                pageUtil.getLimit(),
                pageUtil.getPage()
        );
    }

    // 把文章实体列表转换成前端列表 VO。
    private List<BlogListVO> convertToBlogListVOList(
            List<Blog> blogList) {

        // 查询结果为空时返回空列表。
        if (CollectionUtils.isEmpty(blogList)) {
            return new ArrayList<>();
        }

        // 收集当前页文章的非空分类 ID。
        List<Integer> categoryIds = blogList.stream()
                .map(Blog::getBlogCategoryId)
                .filter(categoryId ->
                        categoryId != null && categoryId > 0)
                .distinct()
                .collect(Collectors.toList());

        // 建立分类 ID 到分类图标的映射。
        Map<Integer, String> categoryIconMap = new HashMap<>();

        if (!categoryIds.isEmpty()) {
            List<BlogCategory> categories =
                    blogCategoryMapper.selectByCategoryIds(
                            categoryIds
                    );

            if (!CollectionUtils.isEmpty(categories)) {
                for (BlogCategory category : categories) {
                    categoryIconMap.put(
                            category.getCategoryId(),
                            category.getCategoryIcon()
                    );
                }
            }
        }

        List<BlogListVO> result = new ArrayList<>();

        for (Blog blog : blogList) {

            // 创建列表展示对象。
            BlogListVO blogListVO = new BlogListVO();

            // 复制实体和 VO 中同名的属性。
            BeanUtils.copyProperties(blog, blogListVO);

            // 设置分类图标。
            blogListVO.setBlogCategoryIcon(
                    categoryIconMap.get(
                            blog.getBlogCategoryId()
                    )
            );

            result.add(blogListVO);
        }

        return result;
    }

    // 把文章实体转换为详情返回对象。
    private BlogDetailVO buildBlogDetail(Blog blog) {

        BlogDetailVO detailVO = new BlogDetailVO();
        BeanUtils.copyProperties(blog, detailVO);
        detailVO.setBlogTags(parseTags(blog.getBlogTags()));
        detailVO.setBlogContent(
                MarkDownUtil.mdToHtml(blog.getBlogContent())
        );

        if (blog.getBlogCategoryId() != null
                && blog.getBlogCategoryId() > 0) {

            BlogCategory category =
                    blogCategoryMapper.selectByPrimaryKey(
                            blog.getBlogCategoryId()
                    );

            if (category != null) {
                detailVO.setBlogCategoryIcon(
                        category.getCategoryIcon()
                );
            }
        }

        Map<String, Object> commentParams = new HashMap<>();
        commentParams.put("page", 1);
        commentParams.put("limit", 1);
        commentParams.put("blogId", blog.getBlogId());
        commentParams.put("commentStatus", 1);

        PageQueryUtil commentPageUtil =
                new PageQueryUtil(commentParams);

        detailVO.setCommentCount(
                blogCommentMapper.getTotalBlogComments(
                        commentPageUtil
                )
        );

        return detailVO;
    }

    // 根据分类 ID 补全文章中的分类名称。
    private String applyCategoryName(Blog blog) {

        if (blog == null || blog.getBlogCategoryId() == null) {
            return "请选择文章分类";
        }

        BlogCategory category =
                blogCategoryMapper.selectByPrimaryKey(
                        blog.getBlogCategoryId()
                );

        if (category == null) {
            return "文章分类不存在";
        }

        blog.setBlogCategoryName(category.getCategoryName());
        return null;
    }

    // 为未填写自定义路径的文章生成一个可访问路径。
    private String normalizeSubUrl(String subUrl) {

        if (StringUtils.hasText(subUrl)) {
            return subUrl.trim();
        }

        return "article-" + System.currentTimeMillis();
    }

    // 删除旧关系后，为文章重新建立标签关系。
    private void replaceTagRelations(Blog blog) {

        blogTagRelationMapper.deleteByBlogId(blog.getBlogId());

        Set<String> tagNames = new LinkedHashSet<>(
                parseTags(blog.getBlogTags())
        );

        if (tagNames.isEmpty()) {
            return;
        }

        List<BlogTagRelation> relations = new ArrayList<>();

        for (String tagName : tagNames) {
            BlogTag tag = blogTagMapper.selectByTagName(tagName);

            if (tag == null) {
                tag = new BlogTag();
                tag.setTagName(tagName);

                if (blogTagMapper.insertSelective(tag) <= 0) {
                    throw new IllegalStateException("标签保存失败");
                }
            }

            if (tag.getTagId() == null) {
                throw new IllegalStateException("标签 ID 获取失败");
            }

            BlogTagRelation relation = new BlogTagRelation();
            relation.setBlogId(blog.getBlogId());
            relation.setTagId(tag.getTagId());
            relations.add(relation);
        }

        if (blogTagRelationMapper.batchInsert(relations) <= 0) {
            throw new IllegalStateException("文章标签关系保存失败");
        }
    }

    // 把逗号分隔的标签转换为字符串列表。
    private List<String> parseTags(String blogTags) {

        if (!StringUtils.hasText(blogTags)) {
            return new ArrayList<>();
        }

        return Arrays.stream(blogTags.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .toList();
    }
}
