package com.melodystream.server.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.melodystream.server.common.ApiResponse;
import com.melodystream.server.common.CurrentUserId;
import com.melodystream.server.dto.request.FavoriteRequest;
import com.melodystream.server.entity.Favorite;
import com.melodystream.server.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/favorites")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @PostMapping
    public ApiResponse<Void> addFavorite(
            @CurrentUserId Long userId,
            @RequestBody FavoriteRequest request) {
        favoriteService.addFavorite(userId, request.getSongId(), request.getSongName(), request.getArtist(),
                request.getCover(), request.getDuration());
        return ApiResponse.success();
    }

    @DeleteMapping("/{songId}")
    public ApiResponse<Void> removeFavorite(
            @CurrentUserId Long userId,
            @PathVariable Long songId) {
        favoriteService.removeFavorite(userId, songId);
        return ApiResponse.success();
    }

    @GetMapping
    public ApiResponse<IPage<Favorite>> getFavorites(
            @CurrentUserId Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(favoriteService.getFavorites(userId, page, size));
    }

    @DeleteMapping("/batch")
    public ApiResponse<Void> batchRemove(
            @CurrentUserId Long userId,
            @RequestBody List<Long> songIds) {
        favoriteService.batchRemove(userId, songIds);
        return ApiResponse.success();
    }
}
