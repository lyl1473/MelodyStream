package com.melodystream.server.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.*;

@Service
public class AiService {

    private final RestClient restClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String apiKey;
    private final String model;

    // 预设场景歌单
    private static final Map<String, List<Map<String, Object>>> SCENE_SONGS = new LinkedHashMap<>();

    static {
        SCENE_SONGS.put("运动", listOf(
                mapOf("name", "本草纲目", "artist", "周杰伦"),
                mapOf("name", "双截棍", "artist", "周杰伦"),
                mapOf("name", "逆战", "artist", "张杰"),
                mapOf("name", "奔跑", "artist", "羽泉"),
                mapOf("name", "我相信", "artist", "杨培安"),
                mapOf("name", "倔强", "artist", "五月天"),
                mapOf("name", "追梦赤子心", "artist", "GALA"),
                mapOf("name", "夜曲", "artist", "周杰伦"),
                mapOf("name", "龙的传人", "artist", "王力宏"),
                mapOf("name", "改变自己", "artist", "王力宏")
        ));
        SCENE_SONGS.put("学习", listOf(
                mapOf("name", "晴天", "artist", "周杰伦"),
                mapOf("name", "七里香", "artist", "周杰伦"),
                mapOf("name", "稻香", "artist", "周杰伦"),
                mapOf("name", "安静", "artist", "周杰伦"),
                mapOf("name", "遇见", "artist", "孙燕姿"),
                mapOf("name", "明天你好", "artist", "牛奶咖啡"),
                mapOf("name", "平凡之路", "artist", "朴树"),
                mapOf("name", "光", "artist", "刘惜君"),
                mapOf("name", "岁月神偷", "artist", "金玟岐"),
                mapOf("name", "成都", "artist", "赵雷")
        ));
        SCENE_SONGS.put("睡前", listOf(
                mapOf("name", "安和桥", "artist", "宋冬野"),
                mapOf("name", "南山南", "artist", "马頔"),
                mapOf("name", "天空之城", "artist", "李志"),
                mapOf("name", "稳稳的幸福", "artist", "陈奕迅"),
                mapOf("name", "好久不见", "artist", "陈奕迅"),
                mapOf("name", "独家记忆", "artist", "陈小春"),
                mapOf("name", "小幸运", "artist", "田馥甄"),
                mapOf("name", "匆匆那年", "artist", "王菲"),
                mapOf("name", "那些年", "artist", "胡夏"),
                mapOf("name", "一次就好", "artist", "杨宗纬")
        ));
        SCENE_SONGS.put("旅行", listOf(
                mapOf("name", "旅行的意义", "artist", "陈绮贞"),
                mapOf("name", "蓝莲花", "artist", "许巍"),
                mapOf("name", "曾经的你", "artist", "许巍"),
                mapOf("name", "去大理", "artist", "郝云"),
                mapOf("name", "平凡之路", "artist", "朴树"),
                mapOf("name", "公路之歌", "artist", "痛仰乐队"),
                mapOf("name", "活着", "artist", "郝云"),
                mapOf("name", "成都", "artist", "赵雷"),
                mapOf("name", "理想", "artist", "赵雷"),
                mapOf("name", "生如夏花", "artist", "朴树")
        ));
        SCENE_SONGS.put("雨天", listOf(
                mapOf("name", "雨天", "artist", "孙燕姿"),
                mapOf("name", "听见下雨的声音", "artist", "周杰伦"),
                mapOf("name", "雨一直下", "artist", "张宇"),
                mapOf("name", "六月的雨", "artist", "胡歌"),
                mapOf("name", "雨爱", "artist", "杨丞琳"),
                mapOf("name", "江南", "artist", "林俊杰"),
                mapOf("name", "青花瓷", "artist", "周杰伦"),
                mapOf("name", "兰亭序", "artist", "周杰伦"),
                mapOf("name", "发如雪", "artist", "周杰伦"),
                mapOf("name", "东风破", "artist", "周杰伦")
        ));
        SCENE_SONGS.put("放松", listOf(
                mapOf("name", "走马", "artist", "陈粒"),
                mapOf("name", "奇妙能力歌", "artist", "陈粒"),
                mapOf("name", "性空山", "artist", "陈粒"),
                mapOf("name", "历历万乡", "artist", "陈粒"),
                mapOf("name", "桥豆麻袋", "artist", "陈粒"),
                mapOf("name", "小半", "artist", "陈粒"),
                mapOf("name", "光年之外", "artist", "邓紫棋"),
                mapOf("name", "泡沫", "artist", "邓紫棋"),
                mapOf("name", "句号", "artist", "邓紫棋"),
                mapOf("name", "倒数", "artist", "邓紫棋")
        ));
        SCENE_SONGS.put("工作", listOf(
                mapOf("name", "年少有为", "artist", "李荣浩"),
                mapOf("name", "麻雀", "artist", "李荣浩"),
                mapOf("name", "李白", "artist", "李荣浩"),
                mapOf("name", "模特", "artist", "李荣浩"),
                mapOf("name", "戒烟", "artist", "李荣浩"),
                mapOf("name", "演员", "artist", "薛之谦"),
                mapOf("name", "丑八怪", "artist", "薛之谦"),
                mapOf("name", "刚刚好", "artist", "薛之谦"),
                mapOf("name", "意外", "artist", "薛之谦"),
                mapOf("name", "认真的雪", "artist", "薛之谦")
        ));
        SCENE_SONGS.put("恋爱", listOf(
                mapOf("name", "告白气球", "artist", "周杰伦"),
                mapOf("name", "简单爱", "artist", "周杰伦"),
                mapOf("name", "爱你", "artist", "王心凌"),
                mapOf("name", "有点甜", "artist", "汪苏泷/By2"),
                mapOf("name", "小酒窝", "artist", "林俊杰/蔡卓妍"),
                mapOf("name", "今天你要嫁给我", "artist", "陶喆/蔡依林"),
                mapOf("name", "一生有你", "artist", "水木年华"),
                mapOf("name", "童话", "artist", "光良"),
                mapOf("name", "不得不爱", "artist", "潘玮柏/弦子"),
                mapOf("name", "知足", "artist", "五月天")
        ));
    }

    public AiService(@Value("${melodystream.ai.api-key}") String apiKey,
                     @Value("${melodystream.ai.model}") String model) {
        this.apiKey = apiKey;
        this.model = model;
        this.restClient = RestClient.builder().build();
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> generatePlaylist(String mood) {
        // 检查是否有真实的 API Key
        if (apiKey == null || apiKey.isEmpty() || "sk-placeholder".equals(apiKey)) {
            return mockGenerate(mood);
        }

        // 调用 Moonshot API
        try {
            String prompt = "你是一个音乐推荐助手。根据用户描述的场景推荐10首中文歌曲。" +
                    "必须以JSON格式返回，不要输出其他内容。格式：\n" +
                    "{\"name\":\"歌单名称\",\"reason\":\"推荐理由\",\"songs\":[{\"name\":\"歌名\",\"artist\":\"歌手\",\"reason\":\"推荐原因\"}]}\n" +
                    "用户场景：" + mood;

            Map<String, Object> requestBody = new LinkedHashMap<>();
            requestBody.put("model", model);
            requestBody.put("temperature", 0.7);
            requestBody.put("messages", listOf(
                    mapOf("role", "system", "content", "你是专业的音乐推荐助手，只输出JSON"),
                    mapOf("role", "user", "content", prompt)
            ));

            String response = restClient.post()
                    .uri("https://api.moonshot.cn/v1/chat/completions")
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            List<Map<String, Object>> choices = (List<Map<String, Object>>) result.get("choices");
            if (choices != null && !choices.isEmpty()) {
                Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                String content = (String) message.get("content");
                // 尝试从返回中提取 JSON
                int start = content.indexOf('{');
                int end = content.lastIndexOf('}');
                if (start >= 0 && end > start) {
                    return objectMapper.readValue(content.substring(start, end + 1), Map.class);
                }
            }
        } catch (Exception e) {
            System.out.println("[AI] API调用失败，使用模拟数据: " + e.getMessage());
        }
        return mockGenerate(mood);
    }

    // 模拟生成
    private Map<String, Object> mockGenerate(String mood) {
        List<Map<String, Object>> matched = null;

        // 按关键词匹配场景
        for (Map.Entry<String, List<Map<String, Object>>> entry : SCENE_SONGS.entrySet()) {
            if (mood.contains(entry.getKey())) {
                matched = entry.getValue();
                break;
            }
        }
        if (matched == null) {
            // 默认返回运动歌单
            matched = SCENE_SONGS.get("运动");
        }

        List<Map<String, Object>> songs = new ArrayList<>();
        for (Map<String, Object> s : matched) {
            Map<String, Object> song = new LinkedHashMap<>();
            song.put("name", s.get("name"));
            song.put("artist", s.get("artist"));
            song.put("reason", "适合当前场景");
            songs.add(song);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("name", mood + "专属歌单");
        result.put("reason", "根据您描述的\"" + mood + "\"场景，为您推荐以下歌曲，希望您喜欢！");
        result.put("songs", songs);
        return result;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> mapOf(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put((String) kv[i], kv[i + 1]);
        return m;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> listOf(Map<String, Object>... items) {
        return new ArrayList<>(Arrays.asList(items));
    }
}
