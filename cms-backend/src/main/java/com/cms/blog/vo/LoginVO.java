package com.cms.blog.vo;

import lombok.Data;

@Data
public class LoginVO {

    private String token;
    private UserVO user;
}
