package com.agrimall.dto;

import lombok.Data;

@Data
public class UserUpdateProfileDTO {

    private String nickname;
    private String avatar;
    private String phone;
    private String email;
}
