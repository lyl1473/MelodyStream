package com.melodystream.server.controller;

import com.melodystream.server.common.ApiResponse;
import com.melodystream.server.service.CloudMusicApiService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/search")
public class SearchController {

    private final CloudMusicApiService cloudMusicApiService;

    public SearchController(CloudMusicApiService cloudMusicApiService) {
        this.cloudMusicApiService = cloudMusicApiService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "30") int size) {
        Map<String, Object> data = cloudMusicApiService.search(keyword, type, page, size);
        return ApiResponse.success(data);
    }

    @GetMapping("/suggest")
    public ApiResponse<Map<String, Object>> suggest(@RequestParam String keywords) {
        Map<String, Object> data = cloudMusicApiService.search(keywords, 1, 1, 5);
        // 提取建议格式：{ songs: [...], artists: [...], albums: [...] }
        Map<String, Object> result = new java.util.LinkedHashMap<>();
        Map<String, Object> dataResult = data;
        result.put("result", dataResult);
        return ApiResponse.success(result);
    }
}