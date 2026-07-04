package com.melodystream.server.dto.request;

import lombok.Data;

@Data
public class FavoriteRequest {
    private String songId;
    private String songName;
    private String artist;
    private String cover;
    private Long duration;
}
