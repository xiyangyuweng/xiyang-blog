package com.xiyang.my_blog.service.impl;

import com.xiyang.my_blog.dao.BlogConfigMapper;
import com.xiyang.my_blog.entity.BlogConfig;
import com.xiyang.my_blog.service.ConfigService;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// 站点配置业务实现。
@Service
public class ConfigServiceImpl implements ConfigService {

    // 站点默认配置。
    private static final Map<String, String> DEFAULT_CONFIGS =
            defaultConfigs();

    // 配置 Mapper。
    private final BlogConfigMapper blogConfigMapper;

    // 单一构造方法由 Spring 自动注入。
    public ConfigServiceImpl(
            BlogConfigMapper blogConfigMapper) {
        this.blogConfigMapper = blogConfigMapper;
    }

    // 配置存在时更新，不存在时新增。
    @Override
    public int updateConfig(
            String configName,
            String configValue) {

        if (!StringUtils.hasText(configName)
                || configValue == null) {
            return 0;
        }

        String normalizedName = configName.trim();
        LocalDateTime now = LocalDateTime.now();
        BlogConfig existing =
                blogConfigMapper.selectByPrimaryKey(
                        normalizedName
                );

        if (existing == null) {
            BlogConfig config = new BlogConfig();
            config.setConfigName(normalizedName);
            config.setConfigValue(configValue);
            config.setCreateTime(now);
            config.setUpdateTime(now);

            return blogConfigMapper.insertSelective(config);
        }

        existing.setConfigValue(configValue);
        existing.setUpdateTime(now);

        return blogConfigMapper
                .updateByPrimaryKeySelective(existing);
    }

    // 数据库配置覆盖默认值，缺失项继续保留默认值。
    @Override
    public Map<String, String> getAllConfigs() {

        Map<String, String> result =
                new LinkedHashMap<>(DEFAULT_CONFIGS);

        List<BlogConfig> configs =
                blogConfigMapper.selectAll();

        if (configs != null) {
            for (BlogConfig config : configs) {
                if (StringUtils.hasText(config.getConfigName())) {
                    result.put(
                            config.getConfigName(),
                            config.getConfigValue() == null
                                    ? ""
                                    : config.getConfigValue()
                    );
                }
            }
        }

        return result;
    }

    // 创建不可变的默认配置。
    private static Map<String, String> defaultConfigs() {

        Map<String, String> defaults = new LinkedHashMap<>();
        defaults.put("websiteName", "个人博客");
        defaults.put(
                "websiteDescription",
                "用于记录技术与生活的个人博客"
        );
        defaults.put("websiteLogo", "/upload/default-logo.png");
        defaults.put("websiteIcon", "/upload/default-icon.png");
        defaults.put("yourAvatar", "/upload/default-avatar.png");
        defaults.put("yourName", "博客作者");
        defaults.put("yourEmail", "");
        defaults.put("footerAbout", "保持记录，保持思考。");
        defaults.put("footerICP", "");
        defaults.put("footerCopyRight", "");
        defaults.put("footerPoweredBy", "My-Blog");
        defaults.put("footerPoweredByURL", "##");

        return Map.copyOf(defaults);
    }
}
