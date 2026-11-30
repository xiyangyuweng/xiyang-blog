package com.xiyang.my_blog.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

// 站点配置实体，对应数据库 tb_config 表。
@Data
public class BlogConfig {

    // 配置项名称。
    private String configName;

    // 配置项值。
    private String configValue;

    // 创建时间。
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    // 更新时间。
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    // 手动覆盖 Lombok 的 setter，保留去除首尾空格的行为。
    public void setConfigName(String configName) {
        this.configName = configName == null
                ? null
                : configName.trim();
    }

    // 去除配置值首尾空格。
    public void setConfigValue(String configValue) {
        this.configValue = configValue == null
                ? null
                : configValue.trim();
    }
}
