package com.melodystream.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.melodystream.server.entity.History;
import com.melodystream.server.mapper.HistoryMapper;
import com.melodystream.server.service.HistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class HistoryServiceImpl implements HistoryService {

    @Autowired
    private HistoryMapper historyMapper;

    @Override
    public void addHistory(Long userId, String songId, String songName, String artist, String cover, Long duration) {
        // 如果已有同歌曲的历史，先删掉（保证最新记录在最前）
        LambdaQueryWrapper<History> delWrapper = new LambdaQueryWrapper<>();
        delWrapper.eq(History::getUserId, userId);
        delWrapper.eq(History::getSongId, songId);
        historyMapper.delete(delWrapper);

        History history = new History();
        history.setUserId(userId);
        history.setSongId(songId);
        history.setSongName(songName);
        history.setArtist(artist);
        history.setCover(cover);
        history.setDuration(duration);
        history.setPlayedAt(LocalDateTime.now());
        history.setDelFlag(0);
        historyMapper.insert(history);
    }

    @Override
    public IPage<History> getHistory(Long userId, int page, int size) {
        Page<History> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<History> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(History::getUserId, userId);
        wrapper.orderByDesc(History::getPlayedAt);
        return historyMapper.selectPage(pageObj, wrapper);
    }

    @Override
    public void clearHistory(Long userId) {
        LambdaQueryWrapper<History> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(History::getUserId, userId);
        historyMapper.delete(wrapper);
    }
}
