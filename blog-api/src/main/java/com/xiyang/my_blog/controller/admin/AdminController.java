package com.xiyang.my_blog.controller.admin;

import cn.hutool.captcha.ShearCaptcha;
import com.xiyang.my_blog.entity.AdminUser;
import com.xiyang.my_blog.service.AdminUserService;
import com.xiyang.my_blog.util.Result;
import com.xiyang.my_blog.util.ResultGenerator;

import jakarta.servlet.http.HttpSession;

import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

// 后台登录和当前管理员信息接口。
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    // 验证码在 Session 中使用的属性名。
    private static final String VERIFY_CODE_SESSION_KEY = "verifyCode";

    // 管理员业务接口。
    private final AdminUserService adminUserService;

    // 单一构造方法由 Spring 自动注入。
    public AdminController(
            AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    // 使用用户名、密码和验证码登录后台。
    @PostMapping("/login")
    public Result<Map<String, Object>> login(
            @RequestParam("userName") String userName,
            @RequestParam("password") String password,
            @RequestParam("verifyCode") String verifyCode,
            HttpSession session) {

        if (!StringUtils.hasText(verifyCode)) {
            return ResultGenerator.genFailResult("验证码不能为空");
        }

        if (!StringUtils.hasText(userName)
                || !StringUtils.hasText(password)) {
            return ResultGenerator.genFailResult(
                    "用户名或密码不能为空"
            );
        }

        ShearCaptcha captcha = (ShearCaptcha) session.getAttribute(
                VERIFY_CODE_SESSION_KEY
        );

        if (captcha == null || !captcha.verify(verifyCode)) {
            return ResultGenerator.genFailResult("验证码错误");
        }

        AdminUser adminUser = adminUserService.login(
                userName,
                password
        );

        if (adminUser == null) {
            return ResultGenerator.genFailResult("登录失败");
        }

        session.setAttribute(
                "loginUserId",
                adminUser.getAdminUserId()
        );
        session.setAttribute(
                "loginUser",
                adminUser.getNickName()
        );

        return ResultGenerator.genSuccessResult(
                profileData(adminUser)
        );
    }

    // 退出后台登录。
    @PostMapping("/logout")
    public Result<Boolean> logout(HttpSession session) {
        session.invalidate();
        return ResultGenerator.genSuccessResult(true);
    }

    // 查询当前登录管理员资料。
    @GetMapping("/profile")
    public Result<Map<String, Object>> profile(
            HttpSession session) {

        Integer adminUserId =
                (Integer) session.getAttribute("loginUserId");

        AdminUser adminUser =
                adminUserService.getUserDetailById(adminUserId);

        if (adminUser == null) {
            return ResultGenerator.genErrorResult(
                    401,
                    "管理员不存在"
            );
        }

        return ResultGenerator.genSuccessResult(
                profileData(adminUser)
        );
    }

    // 修改当前管理员密码，成功后要求重新登录。
    @PostMapping("/profile/password")
    public Result<Boolean> updatePassword(
            @RequestParam("originalPassword")
            String originalPassword,
            @RequestParam("newPassword")
            String newPassword,
            HttpSession session) {

        if (!StringUtils.hasText(originalPassword)
                || !StringUtils.hasText(newPassword)) {
            return ResultGenerator.genFailResult(
                    "原密码和新密码不能为空"
            );
        }

        Integer adminUserId =
                (Integer) session.getAttribute("loginUserId");

        Boolean updated = adminUserService.updatePassword(
                adminUserId,
                originalPassword,
                newPassword
        );

        if (!Boolean.TRUE.equals(updated)) {
            return ResultGenerator.genFailResult(
                    "原密码不正确或修改失败"
            );
        }

        session.invalidate();
        return ResultGenerator.genSuccessResult(true);
    }

    // 构建不包含密码摘要的管理员资料。
    private Map<String, Object> profileData(
            AdminUser adminUser) {

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("adminUserId", adminUser.getAdminUserId());
        data.put("loginUserName", adminUser.getLoginUserName());
        data.put("nickName", adminUser.getNickName());
        return data;
    }
}
