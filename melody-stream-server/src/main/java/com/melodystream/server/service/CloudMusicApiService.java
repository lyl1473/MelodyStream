package com.melodystream.server.service;

import java.util.Map;

public interface CloudMusicApiService {

    Map<String, Object> search(String keywords);

    Map<String, Object> getRecommendPlaylists(int page, int size);

    Map<String, Object> getPlaylistDetail(Long id);

    Map<String, Object> getCharts();

    Map<String, Object> getArtists(int type, int area, int page, int size);

    Map<String, Object> getArtistDetail(Long id);

    Map<String, Object> getArtistSongs(Long id);

    Map<String, Object> getArtistAlbums(Long id, int page, int size);

    Map<String, Object> getSimilarArtists(Long id);

    Map<String, Object> getAlbumDetail(Long id);

    Map<String, Object> search(String keyword, int type, int page, int size);

    Map<String, Object> getLyric(Long id);
}
