package com.melodystream.server.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.melodystream.server.common.ApiResponse;
import com.melodystream.server.common.CurrentUserId;
import com.melodystream.server.dto.request.FavoriteRequest;
import com.melodystream.server.entity.History;
import com.melodystream.server.service.HistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/history")
public class HistoryController {

    @Autowired
    private HistoryService historyService;

    @PostMapping
    public ApiResponse<Void> addHistory(@CurrentUserId Long userId, @RequestBody FavoriteRequest
            request) {
        // HistoryRequest 和 FavoriteRequest 字段一样，可以直接复用或新建
        historyService.addHistory(userId, request.getSongId(), request.getSongName(),
                request.getArtist(), request.getCover(), request.getDuration());
        return ApiResponse.success();
    }

    @GetMapping
    public ApiResponse<IPage<History>> getHistory(@CurrentUserId Long userId,
                                                  @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(historyService.getHistory(userId, page, size));
    }

    @DeleteMapping
    public ApiResponse<Void> clearHistory(@CurrentUserId Long userId) {
        historyService.clearHistory(userId);
        return ApiResponse.success();
    }
}
