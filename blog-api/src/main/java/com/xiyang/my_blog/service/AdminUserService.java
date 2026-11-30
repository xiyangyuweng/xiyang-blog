package com.xiyang.my_blog.service;

import com.xiyang.my_blog.entity.AdminUser;

// 管理员账号业务接口。
public interface AdminUserService {

    // 校验用户名和密码，成功时返回管理员信息。
    AdminUser login(String userName, String password);

    // 根据管理员 ID 查询账号。
    AdminUser getUserDetailById(Integer adminUserId);

    // 校验原密码并修改密码。
    Boolean updatePassword(
            Integer adminUserId,
            String originalPassword,
            String newPassword
    );
}
