package com.xiyang.my_blog.service;

import java.util.Map;

// 站点配置业务接口。
public interface ConfigService {

    // 更新一个配置项，不存在时自动创建。
    int updateConfig(String configName, String configValue);

    // 查询全部配置，并补全默认值。
    Map<String, String> getAllConfigs();
}
