package com.melodystream.server.dto.request;

import lombok.Data;

@Data
public class UserInfoUpdateRequest {
    private String nickname;
    private String email;
    private Integer gender;
    private String signature;

    private String avatar;
}
