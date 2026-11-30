package com.xiyang.my_blog.dao;

import com.xiyang.my_blog.entity.BlogConfig;

import org.apache.ibatis.annotations.Param;

import java.util.List;

// 站点配置数据库访问接口。
public interface BlogConfigMapper {

    // 查询全部配置项。
    List<BlogConfig> selectAll();

    // 根据配置名称查询配置项。
    BlogConfig selectByPrimaryKey(
            @Param("configName") String configName
    );

    // 插入新的配置项。
    int insertSelective(BlogConfig blogConfig);

    // 只更新非空配置字段。
    int updateByPrimaryKeySelective(BlogConfig blogConfig);
}
