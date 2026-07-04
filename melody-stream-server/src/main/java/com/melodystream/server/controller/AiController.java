package com.melodystream.server.controller;

import com.melodystream.server.common.ApiResponse;
import com.melodystream.server.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/ai")
public class AiController {

    @Autowired
    private AiService aiService;

    @PostMapping("/playlist/generate")
    public ApiResponse<Map<String, Object>> generatePlaylist(@RequestBody Map<String, String> params) {
        String mood = params.getOrDefault("mood", "放松");
        return ApiResponse.success(aiService.generatePlaylist(mood));
    }
}
