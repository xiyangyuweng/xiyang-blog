package com.xiyang.my_blog.config;

import com.xiyang.my_blog.interceptor.AdminLoginInterceptor;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

// 注册后台登录拦截器和上传目录静态映射。
@Configuration
public class MyBlogWebMvcConfigurer implements WebMvcConfigurer {

    // 后台登录拦截器。
    private final AdminLoginInterceptor adminLoginInterceptor;

    // 单一构造方法由 Spring 自动注入。
    public MyBlogWebMvcConfigurer(
            AdminLoginInterceptor adminLoginInterceptor) {
        this.adminLoginInterceptor = adminLoginInterceptor;
    }

    // 后台接口需要登录，登录接口本身除外。
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminLoginInterceptor)
                .addPathPatterns("/api/admin/**")
                .excludePathPatterns("/api/admin/login");
    }

    // 把上传目录映射为 /upload/** 静态资源。
    @Override
    public void addResourceHandlers(
            ResourceHandlerRegistry registry) {

        String uploadLocation = Path.of(
                Constants.FILE_UPLOAD_DIC
        ).toUri().toString();

        registry.addResourceHandler("/upload/**")
                .addResourceLocations(uploadLocation);
    }
}
