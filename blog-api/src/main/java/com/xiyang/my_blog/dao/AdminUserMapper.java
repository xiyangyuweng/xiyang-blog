package com.xiyang.my_blog.dao;

import com.xiyang.my_blog.entity.AdminUser;

import org.apache.ibatis.annotations.Param;

// 管理员数据库访问接口。
public interface AdminUserMapper {

    // 根据用户名和 MD5 密码查询未锁定管理员。
    AdminUser login(
            @Param("userName") String userName,
            @Param("password") String password
    );

    // 根据管理员 ID 查询账号。
    AdminUser selectByPrimaryKey(
            @Param("adminUserId") Integer adminUserId
    );

    // 只更新非空管理员字段。
    int updateByPrimaryKeySelective(AdminUser adminUser);
}
