package com.melodystream.server.service.impl;

import com.melodystream.server.service.CloudMusicApiService;
import com.melodystream.server.service.MockDataService;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.function.Supplier;

@Service
public class CloudMusicApiServiceImpl implements CloudMusicApiService {

    private final RestClient neteaseRestClient;
    private final MockDataService mockData;

    public CloudMusicApiServiceImpl(RestClient neteaseRestClient, MockDataService mockData) {
        this.neteaseRestClient = neteaseRestClient;
        this.mockData = mockData;
    }

    @Override
    public Map<String, Object> search(String keyword, int type, int page, int size) {
        return callWithFallback(
                () -> {
                    int offset = (page - 1) * size;
                    return neteaseRestClient.get()
                            .uri("/search?keywords={keyword}&type={type}&limit={size}&offset={offset}",
                                    keyword, type, size, offset)
                            .retrieve()
                            .body(Map.class);
                },
                () -> mockData.search(keyword, type, page, size)
        );
    }

    @Override
    public Map<String, Object> search(String keywords) {
        return search(keywords, 1, 1, 30);
    }

    @Override
    public Map<String, Object> getAlbumDetail(Long id) {
        return callWithFallback(
                () -> neteaseRestClient.get().uri("/album?id={id}", id).retrieve().body(Map.class),
                () -> mockData.getAlbumDetail(id)
        );
    }

    @Override
    public Map<String, Object> getArtistDetail(Long id) {
        return callWithFallback(
                () -> neteaseRestClient.get().uri("/artist/detail?id={id}", id).retrieve().body(Map.class),
                () -> mockData.getArtistDetail(id)
        );
    }

    @Override
    public Map<String, Object> getArtistSongs(Long id) {
        return callWithFallback(
                () -> neteaseRestClient.get().uri("/artist/songs?id={id}", id).retrieve().body(Map.class),
                () -> mockData.getArtistSongs(id)
        );
    }

    @Override
    public Map<String, Object> getArtistAlbums(Long id, int page, int size) {
        return callWithFallback(
                () -> {
                    int offset = (page - 1) * size;
                    return neteaseRestClient.get()
                            .uri("/artist/album?id={id}&limit={size}&offset={offset}", id, size, offset)
                            .retrieve()
                            .body(Map.class);
                },
                () -> mockData.getArtistAlbums(id, page, size)
        );
    }

    @Override
    public Map<String, Object> getSimilarArtists(Long id) {
        return callWithFallback(
                () -> neteaseRestClient.get().uri("/simi/artist?id={id}", id).retrieve().body(Map.class),
                () -> mockData.getSimilarArtists(id)
        );
    }

    @Override
    public Map<String, Object> getArtists(int type, int area, int page, int size) {
        return callWithFallback(
                () -> {
                    int offset = (page - 1) * size;
                    return neteaseRestClient.get()
                            .uri("/artist/list?type={type}&area={area}&limit={size}&offset={offset}", type, area, size, offset)
                            .retrieve()
                            .body(Map.class);
                },
                () -> mockData.getArtists(type, area, page, size)
        );
    }

    @Override
    public Map<String, Object> getRecommendPlaylists(int page, int size) {
        return callWithFallback(
                () -> {
                    int offset = (page - 1) * size;
                    return neteaseRestClient.get()
                            .uri("/top/playlist?limit={size}&offset={offset}", size, offset)
                            .retrieve()
                            .body(Map.class);
                },
                () -> mockData.getRecommendPlaylists(page, size)
        );
    }

    @Override
    public Map<String, Object> getPlaylistDetail(Long id) {
        return callWithFallback(
                () -> neteaseRestClient.get().uri("/playlist/detail?id={id}", id).retrieve().body(Map.class),
                () -> mockData.getPlaylistDetail(id)
        );
    }

    @Override
    public Map<String, Object> getCharts() {
        return callWithFallback(
                () -> neteaseRestClient.get().uri("/toplist").retrieve().body(Map.class),
                () -> mockData.getCharts()
        );
    }

    @Override
    public Map<String, Object> getLyric(Long id) {
        return callWithFallback(
                () -> neteaseRestClient.get().uri("/lyric?id={id}", id).retrieve().body(Map.class),
                () -> mockData.getLyric(id)
        );
    }

    // 通用调用方法：先试 Node API，失败则用 mock 数据
    @SuppressWarnings("unchecked")
    private <T> T callWithFallback(Supplier<T> apiCall, Supplier<T> fallback) {
        try {
            T result = apiCall.get();
            // 如果返回的是 Map 且包含 code=50000005，说明 Node 连不上网易云
            if (result instanceof Map) {
                Map<String, Object> map = (Map<String, Object>) result;
                Object code = map.get("code");
                if (code != null && "50000005".equals(String.valueOf(code))) {
                    System.out.println("[Mock] Node API 返回 50000005，切换到 mock 数据");
                    return fallback.get();
                }
            }
            return result;
        } catch (Exception e) {
            System.out.println("[Mock] Node API 调用失败: " + e.getMessage() + "，切换到 mock 数据");
            return fallback.get();
        }
    }
}
