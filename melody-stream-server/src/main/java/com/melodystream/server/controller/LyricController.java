package com.melodystream.server.controller;

import com.melodystream.server.common.ApiResponse;
import com.melodystream.server.service.CloudMusicApiService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/lyric")
public class LyricController {

    private final CloudMusicApiService cloudMusicApiService;

    public LyricController(CloudMusicApiService cloudMusicApiService) {
        this.cloudMusicApiService = cloudMusicApiService;
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> getLyric(@PathVariable Long id) {
        Map<String, Object> data = cloudMusicApiService.getLyric(id);
        return ApiResponse.success(data);
    }
}
