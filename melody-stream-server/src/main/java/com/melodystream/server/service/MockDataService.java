package com.melodystream.server.service;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class MockDataService {

    private static final Random RANDOM = new Random();

    public Map<String, Object> search(String keyword, int type, int page, int size) {
        Map<String, Object> result = new HashMap<>(), data = new HashMap<>();
        result.put("code", 200); result.put("message", "success"); result.put("data", data);
        if (type == 1) data.put("songs", mockSongs(keyword, 80));
        else if (type == 100) data.put("artists", mockArtists(keyword, 20));
        else if (type == 10) data.put("albums", mockAlbums(1L, 10));
        else { data.put("songs", mockSongs(keyword, 50)); data.put("artists", mockArtists(keyword, 20)); data.put("albums", mockAlbums(1L, 10)); }
        data.put("songCount", 80); data.put("artistCount", 20); data.put("albumCount", 10);
        return mapOf("result", data, "code", 200);
    }

    public Map<String, Object> getRecommendPlaylists(int page, int size) {
        return mapOf("playlists", mockPlaylists(20), "total", 200, "code", 200, "more", true, "cat", "全部");
    }

    public Map<String, Object> getPlaylistDetail(Long id) {
        return mapOf("playlist", mapOf("id", id, "name", "精选热门歌单",
                "coverImgUrl", "https://picsum.photos/seed/plcover/300",
                "description", "这里收录了当前最热门的中文歌曲，每天更新",
                "creator", mapOf("nickname", "音乐推荐官"),
                "tracks", mockSongs("", 15)),
                "code", 200);
    }

    public Map<String, Object> getCharts() {
        String[] names = {"云音乐飙升榜", "云音乐热歌榜", "云音乐新歌榜", "网易原创歌曲榜", "云音乐说唱榜"};
        String[] updates = {"每日更新", "每日更新", "每日更新", "每周更新", "每周更新"};
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 0; i < names.length; i++)
            list.add(mapOf("id", 100L + i, "name", names[i], "coverImgUrl", "https://picsum.photos/seed/chart" + i + "/200", "updateFrequency", updates[i]));
        return mapOf("list", list, "code", 200);
    }

    public Map<String, Object> getArtists(int type, int area, int page, int size) {
        return mapOf("artists", mockArtists("", 30), "code", 200);
    }

    public Map<String, Object> getArtistDetail(Long id) {
        String[] names = {"周杰伦", "林俊杰", "陈奕迅", "邓紫棋", "王力宏"};
        int idx = id.intValue() - 1;
        String name = idx >= 0 && idx < names.length ? names[idx] : "歌手";
        return mapOf("data", mapOf("artist", mapOf("id", id, "name", name,
                "picUrl", "https://picsum.photos/seed/artist" + idx + "/200",
                "briefDesc", "华语流行音乐歌手，代表作众多")));
    }

    public Map<String, Object> getArtistSongs(Long id) {
        return mapOf("songs", mockSongs("", 20), "total", 20);
    }

    public Map<String, Object> getArtistAlbums(Long id, int page, int size) {
        return mapOf("hotAlbums", mockAlbums(id, 8));
    }

    public Map<String, Object> getSimilarArtists(Long id) {
        return mapOf("artists", mockArtists("", 6));
    }

    public Map<String, Object> getAlbumDetail(Long id) {
        return mapOf("album", mapOf("id", id, "name", "热门精选专辑",
                "picUrl", "https://picsum.photos/seed/album" + id + "/300",
                "description", "这是一张精选专辑，收录了歌手的热门歌曲。",
                "artist", mapOf("name", "周杰伦")),
                "songs", mockSongs("", 12), "code", 200);
    }

    public Map<String, Object> getLyric(Long id) {
        return mapOf("lrc", mapOf("lyric", "[00:00.00]暂无歌词\n[00:30.00]正在播放中...\n"), "code", 200);
    }

    // ===== 私有方法 =====

    private List<Map<String, Object>> mockSongs(String keyword, int count) {
        String[] titles = {"晴天", "七里香", "稻香", "夜曲", "告白气球", "青花瓷", "简单爱", "不能说的秘密",
                "江南", "修炼爱情", "可惜没如果", "她说", "十年", "K歌之王", "富士山下",
                "光年之外", "泡沫", "来自天堂的魔鬼", "倒数", "句号",
                "演员", "丑八怪", "刚刚好", "意外", "认真的雪",
                "年少有为", "麻雀", "李白", "戒烟", "模特",
                "爱你", "爱你一万年", "爱情转移", "爱情呼叫转移", "爱情买卖",
                "海阔天空", "光辉岁月", "真的爱你", "不再犹豫", "大地",
                "红日", "月半小夜曲", "朋友", "约定", "千千阙歌",
                "吻别", "一千个伤心的理由", "心如刀割", "祝福", "一路上有你",
                "童话", "约定", "下一次微笑", "北极星的眼泪", "隐形的翅膀",
                "日不落", "舞娘", "恋爱ing", "志明与春娇", "温柔",
                "拥抱", "突然好想你", "后来的我们", "小幸运", "那些年",
                "有何不可", "清明雨上", "灰色头像", "断桥残雪", "素颜",
                "庐州月", "七秒钟的记忆", "哥只是个传说", "爱情错觉", "痛彻心扉",
                "忘情水", "天意", "冰雨", "男人哭吧不是罪", "练习",
                "月亮代表我的心", "小城故事", "甜蜜蜜", "但愿人长久", "我只在乎你",
                "难念的经", "天龙八部", "铁血丹心", "世间始终你好", "沧海一声笑"};
        String[] artists = {"周杰伦","周杰伦","周杰伦","周杰伦","周杰伦","周杰伦","周杰伦","周杰伦",
                "林俊杰","林俊杰","林俊杰","林俊杰","陈奕迅","陈奕迅","陈奕迅",
                "邓紫棋","邓紫棋","邓紫棋","邓紫棋","邓紫棋",
                "薛之谦","薛之谦","薛之谦","薛之谦","薛之谦",
                "李荣浩","李荣浩","李荣浩","李荣浩","李荣浩",
                "王心凌","刘德华","陈奕迅","陈奕迅","慕容晓晓",
                "Beyond","Beyond","Beyond","Beyond","Beyond",
                "李克勤","李克勤","周华健","王菲","陈慧娴",
                "张学友","张学友","张学友","张学友","张学友",
                "光良","光良","光良","张栋梁","张韶涵",
                "蔡依林","蔡依林","五月天","五月天","五月天",
                "五月天","五月天","五月天","田馥甄","胡夏",
                "许嵩","许嵩","许嵩","许嵩","许嵩",
                "许嵩","徐良","徐良","徐良","郑源",
                "刘德华","刘德华","刘德华","刘德华","刘德华",
                "邓丽君","邓丽君","邓丽君","邓丽君","邓丽君",
                "周华健","周华健","罗文/甄妮","罗文/甄妮","许冠杰"};
        long[] ids = {186016,186015,186014,186013,436514312,185978,185926,185937,
                186116,30859882,32507038,28286784,186126,186129,186133,
                462249216,30167411,464674436,478027338,1361268882,
                317151,317243,439935540,317161,317321,
                108180,1387030808,27959946,1387031056,1387030886,
                10001,10002,10003,10004,10005,
                10006,10007,10008,10009,10010,
                10011,10012,10013,10014,10015,
                10016,10017,10018,10019,10020,
                10021,10022,10023,10024,10025,
                10026,10027,10028,10029,10030,
                10031,10032,10033,10034,10035,
                10036,10037,10038,10039,10040,
                10041,10042,10043,10044,10045,
                10046,10047,10048,10049,10050,
                10051,10052,10053,10054,10055,
                10056,10057,10058,10059,10060};
        // 没关键词或关键词无匹配时返回全部
        boolean hasMatch = false;
        if (keyword != null && !keyword.isEmpty()) {
            for (int i = 0; i < titles.length; i++) {
                if (titles[i].contains(keyword) || artists[i].contains(keyword)) { hasMatch = true; break; }
            }
        }
        List<Map<String, Object>> list = new ArrayList<>();
        int added = 0;
        for (int i = 0; i < titles.length && added < count; i++) {
            if (keyword != null && !keyword.isEmpty() && hasMatch && !titles[i].contains(keyword) && !artists[i].contains(keyword)) continue;
            Map<String, Object> song = new HashMap<>();
            song.put("id", ids[i]);
            song.put("name", titles[i]);
            song.put("dt", 200_000 + RANDOM.nextInt(100_000));
            song.put("duration", song.get("dt"));
            song.put("ar", listOf(mapOf("name", artists[i])));
            song.put("artists", song.get("ar"));
            song.put("al", mapOf("name", titles[i] + " 专辑", "picUrl", "https://picsum.photos/seed/song" + i + "/200"));
            song.put("album", song.get("al"));
            list.add(song);
            added++;
        }
        return list;
    }

    private List<Map<String, Object>> mockPlaylists(int count) {
        String[] names = {"华语热歌榜", "每日推荐", "私人订制", "经典老歌", "抖音热曲",
                "轻音乐助眠", "运动必备", "日语流行", "欧美精选", "KTV热唱"};
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 0; i < count && i < names.length; i++)
            list.add(mapOf("id", 10000L + i, "name", names[i],
                    "coverImgUrl", "https://picsum.photos/seed/pl" + i + "/200",
                    "playCount", 100_000L * (i + 1), "description", "好听的歌曲推荐"));
        return list;
    }

    private List<Map<String, Object>> mockArtists(String keyword, int count) {
        String[] names = {"周杰伦", "林俊杰", "陈奕迅", "邓紫棋", "王力宏",
                "张惠妹", "孙燕姿", "蔡依林", "五月天", "苏打绿",
                "李荣浩", "薛之谦", "毛不易", "许嵩", "徐佳莹",
                "张靓颖", "林志炫", "张信哲", "王菲", "那英"};
        List<Map<String, Object>> list = new ArrayList<>();
        int added = 0;
        for (int i = 0; i < names.length && added < count; i++) {
            if (keyword != null && !keyword.isEmpty() && !names[i].contains(keyword)) continue;
            list.add(mapOf("id", 1L + i, "name", names[i],
                    "img1v1Url", "https://picsum.photos/seed/ar" + i + "/200",
                    "picUrl", "https://picsum.photos/seed/ar" + i + "/200"));
            added++;
        }
        return list;
    }

    private List<Map<String, Object>> mockAlbums(Long artistId, int count) {
        String[][] albumSets = {
            {"最伟大的作品", "叶惠美", "七里香", "十一月的萧邦", "范特西", "魔杰座", "跨时代", "惊叹号"},
            {"伟大的渺小", "和自己对话", "学不会", "因你而在", "新地球", "不为谁而作的歌", "江南", "西界"},
            {"C'mon in~", "认了吧", "上五楼的快活", "不想放手", "怎么样", "黑白灰", "H3M", "准备中"},
            {"摩天动物园", "新的心跳", "Xposed", "启示录", "另一个童话", "毒苹果", "睡皇后", "童话三部曲"},
        };
        int idx = (int) (artistId % albumSets.length);
        String[] names = albumSets[idx];
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 0; i < count && i < names.length; i++)
            list.add(mapOf("id", 100L + i + artistId * 10,
                    "name", names[i],
                    "picUrl", "https://picsum.photos/seed/al" + artistId + "_" + i + "/200",
                    "size", 10 + i));
        return list;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> mapOf(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put((String) kv[i], kv[i + 1]);
        return m;
    }

    private static List<Map<String, Object>> listOf(Map<String, Object>... items) {
        return new ArrayList<>(Arrays.asList(items));
    }
}
