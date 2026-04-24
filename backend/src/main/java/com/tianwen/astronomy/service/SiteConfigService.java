package com.tianwen.astronomy.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.entity.SiteConfig;
import com.tianwen.astronomy.mapper.SiteConfigMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class SiteConfigService {

    private static final String ABOUT_US_KEY = "ABOUT_US";

    private final SiteConfigMapper siteConfigMapper;
    private final ObjectMapper objectMapper;

    public Map<String, Object> getAboutConfig() {
        SiteConfig config = findConfig(ABOUT_US_KEY);
        if (config == null || !StringUtils.hasText(config.getConfigValue())) {
            return defaultAboutConfig();
        }

        try {
            Map<String, Object> parsed = objectMapper.readValue(
                    config.getConfigValue(),
                    new TypeReference<Map<String, Object>>() {
                    }
            );
            return normalizeAboutConfig(parsed);
        } catch (Exception ex) {
            return defaultAboutConfig();
        }
    }

    @Transactional
    public Map<String, Object> saveAboutConfig(Map<String, Object> payload) {
        Map<String, Object> normalized = normalizeAboutConfig(payload);
        String value;
        try {
            value = objectMapper.writeValueAsString(normalized);
        } catch (Exception ex) {
            throw new BusinessException("关于我们配置保存失败");
        }

        SiteConfig config = findConfig(ABOUT_US_KEY);
        if (config == null) {
            config = new SiteConfig();
            config.setConfigKey(ABOUT_US_KEY);
            config.setConfigValue(value);
            config.setDescription("关于我们页面简介配置");
            siteConfigMapper.insert(config);
        } else {
            config.setConfigValue(value);
            config.setDescription("关于我们页面简介配置");
            siteConfigMapper.updateById(config);
        }
        return normalized;
    }

    private SiteConfig findConfig(String key) {
        return siteConfigMapper.selectOne(new LambdaQueryWrapper<SiteConfig>()
                .eq(SiteConfig::getConfigKey, key)
                .last("LIMIT 1"));
    }

    private Map<String, Object> normalizeAboutConfig(Map<String, Object> payload) {
        Map<String, Object> defaults = defaultAboutConfig();
        Map<String, Object> source = payload == null ? Map.of() : payload;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("heroTitle", cleanText(source.get("heroTitle"), (String) defaults.get("heroTitle")));
        result.put("heroSubtitle", cleanText(source.get("heroSubtitle"), (String) defaults.get("heroSubtitle")));
        result.put("clubName", cleanText(source.get("clubName"), (String) defaults.get("clubName")));
        result.put("introParagraphs", normalizeParagraphs(source.get("introParagraphs"), stringList(defaults.get("introParagraphs"))));
        result.put("stats", normalizeStats(source.get("stats"), statList(defaults.get("stats"))));
        return result;
    }

    private Map<String, Object> defaultAboutConfig() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("heroTitle", "关于我们");
        data.put("heroSubtitle", "以观测连接科学，以社团凝聚热爱。");
        data.put("clubName", "天问天文社");
        data.put("introParagraphs", List.of(
                "天问天文社是面向全校学生开放的天文与科学实践社团，长期组织观星、讲座、天文摄影、科普创作和器材实践活动。我们希望把看似遥远的星空，变成每一位同学都能亲自观察、记录和讨论的真实经验。",
                "社团以“仰望星空，探索宇宙，追光同行”为核心标语，重视基础学习，也鼓励成员在摄影、科普、活动策划和设备维护中找到自己的位置。"
        ));
        data.put("stats", List.of(
                stat("2019", "成立时间"),
                stat("200+", "累计成员"),
                stat("6", "职能方向"),
                stat("30+", "年度活动")
        ));
        return data;
    }

    private Map<String, String> stat(String value, String label) {
        Map<String, String> stat = new LinkedHashMap<>();
        stat.put("value", value);
        stat.put("label", label);
        return stat;
    }

    private String cleanText(Object value, String fallback) {
        if (value == null) {
            return fallback;
        }
        String text = String.valueOf(value).trim();
        return StringUtils.hasText(text) ? text : fallback;
    }

    private List<String> normalizeParagraphs(Object value, List<String> fallback) {
        List<String> paragraphs = new ArrayList<>();
        if (value instanceof List<?> list) {
            for (Object item : list) {
                String text = cleanText(item, "");
                if (StringUtils.hasText(text)) {
                    paragraphs.add(text);
                }
            }
        }
        return paragraphs.isEmpty() ? fallback : paragraphs;
    }

    private List<Map<String, String>> normalizeStats(Object value, List<Map<String, String>> fallback) {
        List<Map<String, String>> stats = new ArrayList<>();
        if (value instanceof List<?> list) {
            for (Object item : list) {
                if (!(item instanceof Map<?, ?> map)) {
                    continue;
                }
                String statValue = cleanText(map.get("value"), "");
                String label = cleanText(map.get("label"), "");
                if (StringUtils.hasText(statValue) && StringUtils.hasText(label)) {
                    stats.add(stat(statValue, label));
                }
            }
        }
        return stats.isEmpty() ? fallback : stats;
    }

    @SuppressWarnings("unchecked")
    private List<String> stringList(Object value) {
        return (List<String>) value;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, String>> statList(Object value) {
        return (List<Map<String, String>>) value;
    }
}
