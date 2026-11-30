package com.xiyang.my_blog.controller.admin;

import com.xiyang.my_blog.service.ConfigService;
import com.xiyang.my_blog.util.Result;
import com.xiyang.my_blog.util.ResultGenerator;

import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// 后台站点配置接口。
@RestController
@RequestMapping("/api/admin/configurations")
public class ConfigurationController {

    // 配置业务接口。
    private final ConfigService configService;

    // 单一构造方法由 Spring 自动注入。
    public ConfigurationController(
            ConfigService configService) {
        this.configService = configService;
    }

    // 查询全部站点配置。
    @GetMapping
    public Result<Map<String, String>> list() {
        return ResultGenerator.genSuccessResult(
                configService.getAllConfigs()
        );
    }

    // 更新站点名称、描述、Logo 和图标。
    @PostMapping("/website")
    public Result<Boolean> website(
            @RequestParam(
                    value = "websiteName",
                    required = false
            ) String websiteName,
            @RequestParam(
                    value = "websiteDescription",
                    required = false
            ) String websiteDescription,
            @RequestParam(
                    value = "websiteLogo",
                    required = false
            ) String websiteLogo,
            @RequestParam(
                    value = "websiteIcon",
                    required = false
            ) String websiteIcon) {

        int updated = updateIfPresent("websiteName", websiteName)
                + updateIfPresent(
                        "websiteDescription",
                        websiteDescription
                )
                + updateIfPresent("websiteLogo", websiteLogo)
                + updateIfPresent("websiteIcon", websiteIcon);

        return ResultGenerator.genSuccessResult(updated > 0);
    }

    // 更新作者头像、名称和邮箱。
    @PostMapping("/userInfo")
    public Result<Boolean> userInfo(
            @RequestParam(
                    value = "yourAvatar",
                    required = false
            ) String yourAvatar,
            @RequestParam(
                    value = "yourName",
                    required = false
            ) String yourName,
            @RequestParam(
                    value = "yourEmail",
                    required = false
            ) String yourEmail) {

        int updated = updateIfPresent("yourAvatar", yourAvatar)
                + updateIfPresent("yourName", yourName)
                + updateIfPresent("yourEmail", yourEmail);

        return ResultGenerator.genSuccessResult(updated > 0);
    }

    // 更新页脚配置。
    @PostMapping("/footer")
    public Result<Boolean> footer(
            @RequestParam(
                    value = "footerAbout",
                    required = false
            ) String footerAbout,
            @RequestParam(
                    value = "footerICP",
                    required = false
            ) String footerICP,
            @RequestParam(
                    value = "footerCopyRight",
                    required = false
            ) String footerCopyRight,
            @RequestParam(
                    value = "footerPoweredBy",
                    required = false
            ) String footerPoweredBy,
            @RequestParam(
                    value = "footerPoweredByURL",
                    required = false
            ) String footerPoweredByURL) {

        int updated = updateIfPresent("footerAbout", footerAbout)
                + updateIfPresent("footerICP", footerICP)
                + updateIfPresent(
                        "footerCopyRight",
                        footerCopyRight
                )
                + updateIfPresent(
                        "footerPoweredBy",
                        footerPoweredBy
                )
                + updateIfPresent(
                        "footerPoweredByURL",
                        footerPoweredByURL
                );

        return ResultGenerator.genSuccessResult(updated > 0);
    }

    // 只更新请求中实际提交且有内容的配置项。
    private int updateIfPresent(
            String configName,
            String configValue) {

        if (!StringUtils.hasText(configValue)) {
            return 0;
        }

        return configService.updateConfig(
                configName,
                configValue.trim()
        );
    }
}
