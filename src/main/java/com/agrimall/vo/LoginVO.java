package com.agrimall.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class LoginVO {

    private String token;
    /** JWT 中的角色：admin / user */
    private String role;
    /** 当前登录用户基本信息（不含密码） */
    private UserVO user;

    public LoginVO(String token, String role) {
        this.token = token;
        this.role = role;
    }
}
