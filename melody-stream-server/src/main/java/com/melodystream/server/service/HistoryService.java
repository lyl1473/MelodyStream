package com.melodystream.server.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.melodystream.server.entity.History;

public interface HistoryService {

    /** 记录播放历史 */
    void addHistory(Long userId, String songId, String songName, String artist, String cover, Long
            duration);

    /** 分页查询播放历史（按时间倒序） */
    IPage<History> getHistory(Long userId, int page, int size);

    /** 清空当前用户的播放历史 */
    void clearHistory(Long userId);
}
