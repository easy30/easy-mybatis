package com.github.easy30.easymybatis.core;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 包内 JSON 工具：基于 Jackson（宿主 Spring Boot 项目自带，依赖声明为 optional），
 * 替代原 fastjson 依赖，使本包无第三方 JSON 库。
 * <p>
 * 配置对齐原 fastjson 行为：
 * <ul>
 *   <li>FIELD 可见性 ANY：对齐原 SupportNonPublicField，直接序列化/反序列化 protected/private 字段（Option 对象无 setter）</li>
 *   <li>NON_NULL：对齐 fastjson 默认输出（不输出 null 字段）</li>
 *   <li>FAIL_ON_UNKNOWN_PROPERTIES=false：忽略未知字段，反序列化向前兼容</li>
 * </ul>
 */
public class Json {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY)
            .setSerializationInclusion(JsonInclude.Include.NON_NULL)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private Json() {
    }

    /**
     * 序列化为 JSON 字符串。
     */
    public static String toJson(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("json serialize error: " + e.getOriginalMessage(), e);
        }
    }

    /**
     * 反序列化为指定类型。null 或空串返回 null（对齐 fastjson parseObject 行为）。
     */
    public static <T> T parse(String json, Class<T> clazz) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return MAPPER.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("json parse error: " + e.getOriginalMessage(), e);
        }
    }
}
