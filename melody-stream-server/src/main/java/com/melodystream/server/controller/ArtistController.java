package com.melodystream.server.controller;

import com.melodystream.server.common.ApiResponse;
import com.melodystream.server.service.CloudMusicApiService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/artists")
public class ArtistController {

    private final CloudMusicApiService cloudMusicApiService;

    public ArtistController(CloudMusicApiService cloudMusicApiService) {
        this.cloudMusicApiService = cloudMusicApiService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> getArtists(
            @RequestParam(defaultValue = "-1") int area,
            @RequestParam(defaultValue = "1") int type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "30") int size) {
        Map<String, Object> data = cloudMusicApiService.getArtists(type, area, page, size);
        return ApiResponse.success(data);
    }

    @GetMapping("/{id}/detail")
    public ApiResponse<Map<String, Object>> getArtistDetail(@PathVariable Long id) {
        return ApiResponse.success(cloudMusicApiService.getArtistDetail(id));
    }

    @GetMapping("/{id}/songs")
    public ApiResponse<Map<String, Object>> getArtistSongs(@PathVariable Long id) {
        return ApiResponse.success(cloudMusicApiService.getArtistSongs(id));
    }

    @GetMapping("/{id}/albums")
    public ApiResponse<Map<String, Object>> getArtistAlbums(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(cloudMusicApiService.getArtistAlbums(id, page, size));
    }

    @GetMapping("/{id}/similar")
    public ApiResponse<Map<String, Object>> getSimilarArtists(@PathVariable Long id) {
        return ApiResponse.success(cloudMusicApiService.getSimilarArtists(id));
    }
}
