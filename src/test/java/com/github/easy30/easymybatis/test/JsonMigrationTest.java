package com.github.easy30.easymybatis.test;

import com.github.easy30.easymybatis.CommonProvider;
import com.github.easy30.easymybatis.SelectOption;
import com.github.easy30.easymybatis.UpdateOption;
import com.github.easy30.easymybatis.core.Json;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * fastjson → Jackson 迁移的定向回归测试（不连库）。
 * 覆盖点：
 * 1. Json 工具对 protected/private 字段的序列化/反序列化（对齐原 fastjson SupportNonPublicField，
 *    Option 对象字段 protected 且无 setter，只能靠 FIELD=ANY 可见性注入）；
 * 2. 空串/null 输入返回 null（对齐 fastjson parseObject 行为）；
 * 3. 未知字段忽略（对齐 fastjson 宽容解析）；
 * 4. SelectOption/UpdateOption 的 JSON 往返；
 * 5. CommonProvider options 由 JSONObject 改 Map<String,Object> 后的读写语义；
 * 6. MapperOption.toString 走 Json.toJson。
 */
public class JsonMigrationTest {

    @Test
    public void testProtectedFieldDeserialize() {
        // SelectOption.table 是 protected 字段、无 setter：能注入即证明 FIELD=ANY 生效
        String json = "{\"table\":\"tb_test\",\"foreignColumnThreshold\":-1,\"ignoreQueryAnnotation\":true}";
        SelectOption o = Json.parse(json, SelectOption.class);
        assertNotNull("反序列化结果不应为 null", o);
        assertEquals("tb_test", o.getTable());
        assertEquals(Integer.valueOf(-1), o.getForeignColumnThreshold());
        assertTrue(o.isIgnoreQueryAnnotation());
    }

    @Test
    public void testSerializeContainsFields() {
        SelectOption o = SelectOption.create().table("user").foreignColumnThreshold(5);
        String json = Json.toJson(o);
        assertNotNull("序列化结果不应为 null", json);
        assertTrue("应包含 table: " + json, json.contains("\"table\""));
        assertTrue("应包含 foreignColumnThreshold: " + json, json.contains("foreignColumnThreshold"));
    }

    @Test
    public void testNullAndEmptyInput() {
        assertNull("null 输入应返回 null", Json.parse(null, SelectOption.class));
        assertNull("空串输入应返回 null", Json.parse("", SelectOption.class));
        assertNull("序列化 null 应返回 null", Json.toJson(null));
    }

    @Test
    public void testUnknownFieldIgnored() {
        SelectOption o = Json.parse("{\"table\":\"t\",\"notExistField\":123}", SelectOption.class);
        assertNotNull(o);
        assertEquals("t", o.getTable());
    }

    @Test
    public void testSelectOptionRoundTrip() {
        SelectOption src = SelectOption.create().table("user").foreignColumnThreshold(5);
        SelectOption back = Json.parse(Json.toJson(src), SelectOption.class);
        assertNotNull(back);
        assertEquals("user", back.getTable());
        assertEquals(Integer.valueOf(5), back.getForeignColumnThreshold());
    }

    @Test
    public void testUpdateOptionRoundTrip() {
        UpdateOption src = UpdateOption.create().table("user");
        UpdateOption back = Json.parse(Json.toJson(src), UpdateOption.class);
        assertNotNull(back);
        assertEquals("user", back.getTable());
    }

    @Test
    public void testCommonProviderOptionsMapSemantics() {
        // options 由 JSONObject 改为 Map<String,Object> 后的读写语义
        CommonProvider.setOptions(new LinkedHashMap<String, Object>());
        Map<String, Object> options = CommonProvider.getOptions();
        assertNotNull(options);
        options.put("table", "user");
        options.put("sql", "select 1");
        assertEquals("user", CommonProvider.getOptions().get("table"));
        assertEquals("select 1", CommonProvider.getOptions().get("sql"));
        // getString("sql") 迁移为 get("sql")，值类型保持 String（Provider 内后续按 String 使用）
        assertTrue(CommonProvider.getOptions().get("sql") instanceof String);
    }

    @Test
    public void testMapperOptionToString() {
        SelectOption o = SelectOption.create().table("user");
        String s = o.toString();
        assertNotNull(s);
        assertTrue("toString 应为 JSON: " + s, s.contains("user"));
    }
}
