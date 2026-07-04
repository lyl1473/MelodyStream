package com.melodystream.server.controller;

import com.melodystream.server.common.ApiResponse;
import com.melodystream.server.service.CloudMusicApiService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/discover")
public class DiscoverController {

    private final CloudMusicApiService cloudMusicApiService;

    public DiscoverController(CloudMusicApiService cloudMusicApiService) {
        this.cloudMusicApiService = cloudMusicApiService;
    }

    @GetMapping("/playlists")
    public ApiResponse<Map<String, Object>> getPlaylists(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "30") int size) {
        Map<String, Object> data = cloudMusicApiService.getRecommendPlaylists(page, size);
        return ApiResponse.success(data);
    }

    @GetMapping("/playlists/{id}")
    public ApiResponse<Map<String, Object>> getPlaylistDetail(@PathVariable Long id) {
        Map<String, Object> data = cloudMusicApiService.getPlaylistDetail(id);
        return ApiResponse.success(data);
    }

    @GetMapping("/charts")
    public ApiResponse<Map<String, Object>> getCharts() {
        Map<String, Object> data = cloudMusicApiService.getCharts();
        return ApiResponse.success(data);
    }
}
