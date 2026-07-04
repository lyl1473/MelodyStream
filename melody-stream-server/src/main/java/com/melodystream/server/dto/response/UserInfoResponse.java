package com.melodystream.server.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserInfoResponse {
    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String email;
    private Integer gender;
    private String signature;
    private LocalDateTime createTime;
}
