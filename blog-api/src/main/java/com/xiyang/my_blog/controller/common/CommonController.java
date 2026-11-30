//为什么这个用 @Control,因为验证码是png文件，@RestController是自动返回json文件，不适合


package com.xiyang.my_blog.controller.common;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.ShearCaptcha;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.OutputStream;

// 公共验证码接口，验证码对象临时保存在 Session 中。
@Controller
public class CommonController {

    // Session 中保存验证码对象使用的属性名。
    private static final String VERIFY_CODE_SESSION_KEY = "verifyCode";

    // 生成并输出四位字符的干扰线验证码。
    @GetMapping("/common/kaptcha")
    //throws IOException：输出流有可能抛出 IO 异常,
    // 这里的是Tomcat 构造传入
    public void defaultKaptcha(HttpServletRequest request, HttpServletResponse response) throws IOException {

        // 禁止浏览器和中间代理缓存验证码图片。
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        // 明确告诉浏览器响应内容是一张 PNG 图片。
        response.setContentType("image/png");

        // 创建宽 150、高 30、四位字符、两条干扰线的验证码。
        ShearCaptcha captcha = CaptchaUtil.createShearCaptcha(
                150,
                30,
                4,
                2
        );

        // 保存验证码对象，评论接口后续从同一个 Session 中取出并校验。
        request.getSession().setAttribute(
                VERIFY_CODE_SESSION_KEY,
                captcha
        );

        // 把验证码图片写入 HTTP 响应流。
        try (OutputStream outputStream = response.getOutputStream()) {
            captcha.write(outputStream);
        }
    }
}
