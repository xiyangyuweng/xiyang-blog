package com.xiyang.my_blog.controller.admin;

import com.xiyang.my_blog.service.CommentService;
import com.xiyang.my_blog.util.PageQueryUtil;
import com.xiyang.my_blog.util.Result;
import com.xiyang.my_blog.util.ResultGenerator;

import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// 后台评论管理接口。
@RestController
@RequestMapping("/api/admin/comments")
public class CommentController {

    // 默认分页大小。
    private static final int DEFAULT_PAGE_SIZE = 10;

    // 评论业务接口。
    private final CommentService commentService;

    // 单一构造方法由 Spring 自动注入。
    public CommentController(
            CommentService commentService) {
        this.commentService = commentService;
    }

    // 分页查询评论。
    @GetMapping
    public Result<?> list(
            @RequestParam Map<String, Object> params) {

        params.putIfAbsent("page", 1);
        params.putIfAbsent("limit", DEFAULT_PAGE_SIZE);

        return ResultGenerator.genSuccessResult(
                commentService.getCommentsPage(
                        new PageQueryUtil(params)
                )
        );
    }

    // 批量审核评论。
    @PostMapping("/checkDone")
    public Result<Boolean> checkDone(
            @RequestBody Integer[] ids) {

        if (ids == null || ids.length == 0) {
            return ResultGenerator.genFailResult("评论 ID 不能为空");
        }

        if (!commentService.checkDone(ids)) {
            return ResultGenerator.genFailResult("评论审核失败");
        }

        return ResultGenerator.genSuccessResult(true);
    }

    // 回复已审核评论。
    @PostMapping("/reply")
    public Result<Boolean> reply(
            @RequestParam("commentId") Long commentId,
            @RequestParam("replyBody") String replyBody) {

        if (commentId == null
                || commentId <= 0
                || !StringUtils.hasText(replyBody)) {
            return ResultGenerator.genFailResult(
                    "评论 ID 和回复内容不能为空"
            );
        }

        if (!commentService.reply(commentId, replyBody)) {
            return ResultGenerator.genFailResult(
                    "评论不存在、未审核或回复失败"
            );
        }

        return ResultGenerator.genSuccessResult(true);
    }

    // 删除单条评论。
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(
            @PathVariable("id") Integer id) {

        if (id == null || id <= 0) {
            return ResultGenerator.genFailResult("评论 ID 不合法");
        }

        if (!commentService.deleteBatch(new Integer[]{id})) {
            return ResultGenerator.genFailResult("评论删除失败");
        }

        return ResultGenerator.genSuccessResult(true);
    }
}
