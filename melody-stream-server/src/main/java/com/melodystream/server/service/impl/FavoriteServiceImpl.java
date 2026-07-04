package com.melodystream.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.melodystream.server.entity.Favorite;
import com.melodystream.server.mapper.FavoriteMapper;
import com.melodystream.server.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Override
    public void addFavorite(Long userId, String songId, String songName, String artist, String cover, Long duration) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        wrapper.eq(Favorite::getSongId, songId);
        if (favoriteMapper.selectCount(wrapper) > 0) {
            return;
        }

        Favorite fav = new Favorite();
        fav.setUserId(userId);
        fav.setSongId(songId);
        fav.setSongName(songName);
        fav.setArtist(artist);
        fav.setCover(cover);
        fav.setDuration(duration);
        favoriteMapper.insert(fav);
    }

    @Override
    public void removeFavorite(Long userId, Long songId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        wrapper.eq(Favorite::getSongId, String.valueOf(songId));
        favoriteMapper.delete(wrapper);
    }

    @Override
    public IPage<Favorite> getFavorites(Long userId, int page, int size) {
        Page<Favorite> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        wrapper.orderByDesc(Favorite::getCreateTime);
        return favoriteMapper.selectPage(pageObj, wrapper);
    }

    @Override
    public void batchRemove(Long userId, List<Long> songIds) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        wrapper.in(Favorite::getSongId, songIds.stream().map(String::valueOf).toList());
        favoriteMapper.delete(wrapper);
    }
}
