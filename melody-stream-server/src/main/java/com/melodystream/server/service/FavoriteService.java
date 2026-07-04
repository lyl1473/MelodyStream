package com.melodystream.server.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.melodystream.server.entity.Favorite;

public interface FavoriteService {

    /** 添加收藏 */
    void addFavorite(Long userId, String songId, String songName, String artist, String cover, Long
            duration);

    /** 取消收藏 */
    void removeFavorite(Long userId, Long songId);

    /** 分页查询收藏列表 */
    IPage<Favorite> getFavorites(Long userId, int page, int size);

    /** 批量取消收藏 */
    void batchRemove(Long userId, java.util.List<Long> songIds);
}