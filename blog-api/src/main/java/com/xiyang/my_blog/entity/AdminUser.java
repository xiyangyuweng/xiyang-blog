package com.xiyang.my_blog.entity;

import lombok.Data;
import lombok.ToString;

// 管理员实体，对应数据库 tb_admin_user 表。
@Data
@ToString(exclude = "loginPassword")
public class AdminUser {

    // 管理员 ID。
    private Integer adminUserId;

    // 登录用户名。
    private String loginUserName;

    // MD5 密码摘要。
    private String loginPassword;

    // 后台显示昵称。
    private String nickName;

    // 是否锁定，0 表示正常，1 表示禁止登录。
    private Byte locked;

    // 手动覆盖 Lombok 的 setter，保留去除首尾空格的行为。
    public void setLoginUserName(String loginUserName) {
        this.loginUserName = loginUserName == null
                ? null
                : loginUserName.trim();
    }

    // 去除密码首尾空格。
    public void setLoginPassword(String loginPassword) {
        this.loginPassword = loginPassword == null
                ? null
                : loginPassword.trim();
    }

    // 去除管理员昵称首尾空格。
    public void setNickName(String nickName) {
        this.nickName = nickName == null
                ? null
                : nickName.trim();
    }
}
