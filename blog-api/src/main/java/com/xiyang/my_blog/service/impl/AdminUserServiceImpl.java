package com.xiyang.my_blog.service.impl;

import com.xiyang.my_blog.dao.AdminUserMapper;
import com.xiyang.my_blog.entity.AdminUser;
import com.xiyang.my_blog.service.AdminUserService;
import com.xiyang.my_blog.util.MD5Util;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

// 管理员账号业务实现。
@Service
public class AdminUserServiceImpl implements AdminUserService {

    // 管理员 Mapper。
    private final AdminUserMapper adminUserMapper;

    // 单一构造方法由 Spring 自动注入。
    public AdminUserServiceImpl(
            AdminUserMapper adminUserMapper) {
        this.adminUserMapper = adminUserMapper;
    }

    // 使用 MD5 摘要查询匹配的管理员账号。
    @Override
    public AdminUser login(String userName, String password) {

        if (!StringUtils.hasText(userName)
                || !StringUtils.hasText(password)) {
            return null;
        }

        return adminUserMapper.login(
                userName.trim(),
                MD5Util.encode(password)
        );
    }

    // 根据管理员 ID 查询账号。
    @Override
    public AdminUser getUserDetailById(Integer adminUserId) {

        if (adminUserId == null || adminUserId <= 0) {
            return null;
        }

        return adminUserMapper.selectByPrimaryKey(adminUserId);
    }

    // 原密码正确时更新为新的密码摘要。
    @Override
    public Boolean updatePassword(
            Integer adminUserId,
            String originalPassword,
            String newPassword) {

        if (adminUserId == null
                || !StringUtils.hasText(originalPassword)
                || !StringUtils.hasText(newPassword)) {
            return false;
        }

        AdminUser adminUser =
                adminUserMapper.selectByPrimaryKey(adminUserId);

        if (adminUser == null) {
            return false;
        }

        String originalPasswordMd5 =
                MD5Util.encode(originalPassword);

        if (!originalPasswordMd5.equals(
                adminUser.getLoginPassword())) {
            return false;
        }

        adminUser.setLoginPassword(
                MD5Util.encode(newPassword)
        );

        return adminUserMapper
                .updateByPrimaryKeySelective(adminUser) > 0;
    }
}
