package com.melodystream.server.controller;

import com.melodystream.server.common.ApiResponse;
import com.melodystream.server.service.CloudMusicApiService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/albums")
public class AlbumController {

    private final CloudMusicApiService cloudMusicApiService;

    public AlbumController(CloudMusicApiService cloudMusicApiService) {
        this.cloudMusicApiService = cloudMusicApiService;
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> getAlbumDetail(@PathVariable Long id) {
        Map<String, Object> data = cloudMusicApiService.getAlbumDetail(id);
        return ApiResponse.success(data);
    }
}