package com.xiyang.my_blog.controller.admin;

import com.xiyang.my_blog.entity.BlogLink;
import com.xiyang.my_blog.service.LinkService;
import com.xiyang.my_blog.util.PageQueryUtil;
import com.xiyang.my_blog.util.Result;
import com.xiyang.my_blog.util.ResultGenerator;

import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// 后台友情链接管理接口。
@RestController
@RequestMapping("/api/admin/links")
public class LinkController {

    // 默认分页大小。
    private static final int DEFAULT_PAGE_SIZE = 10;

    // 友情链接业务接口。
    private final LinkService linkService;

    // 单一构造方法由 Spring 自动注入。
    public LinkController(LinkService linkService) {
        this.linkService = linkService;
    }

    // 分页查询友情链接。
    @GetMapping
    public Result<?> list(
            @RequestParam Map<String, Object> params) {

        params.putIfAbsent("page", 1);
        params.putIfAbsent("limit", DEFAULT_PAGE_SIZE);

        return ResultGenerator.genSuccessResult(
                linkService.getBlogLinkPage(
                        new PageQueryUtil(params)
                )
        );
    }

    // 新增友情链接。
    @PostMapping
    public Result<Boolean> save(
            @RequestBody BlogLink link) {

        String validationMessage = validate(link);

        if (validationMessage != null) {
            return ResultGenerator.genFailResult(validationMessage);
        }

        link.setIsDeleted((byte) 0);
        return ResultGenerator.genSuccessResult(
                linkService.saveLink(link)
        );
    }

    // 修改友情链接。
    @PutMapping("/{id}")
    public Result<Boolean> update(
            @PathVariable("id") Integer id,
            @RequestBody BlogLink link) {

        if (id == null || id <= 0) {
            return ResultGenerator.genFailResult(
                    "友情链接 ID 不合法"
            );
        }

        String validationMessage = validate(link);

        if (validationMessage != null) {
            return ResultGenerator.genFailResult(validationMessage);
        }

        link.setLinkId(id);

        if (!linkService.updateLink(link)) {
            return ResultGenerator.genFailResult(
                    "友情链接不存在或修改失败"
            );
        }

        return ResultGenerator.genSuccessResult(true);
    }

    // 删除友情链接。
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(
            @PathVariable("id") Integer id) {

        if (id == null || id <= 0) {
            return ResultGenerator.genFailResult(
                    "友情链接 ID 不合法"
            );
        }

        if (!linkService.deleteBatch(new Integer[]{id})) {
            return ResultGenerator.genFailResult("友情链接删除失败");
        }

        return ResultGenerator.genSuccessResult(true);
    }

    // 校验友情链接必要字段。
    private String validate(BlogLink link) {

        if (link == null) {
            return "友情链接数据不能为空";
        }

        if (link.getLinkType() == null) {
            return "请选择友情链接类别";
        }

        if (!StringUtils.hasText(link.getLinkName())) {
            return "请输入网站名称";
        }

        if (!StringUtils.hasText(link.getLinkUrl())) {
            return "请输入网站地址";
        }

        if (!StringUtils.hasText(link.getLinkDescription())) {
            return "请输入网站描述";
        }

        if (link.getLinkRank() == null) {
            return "请输入排序值";
        }

        return null;
    }
}
