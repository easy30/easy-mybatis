package com.github.easy30.easymybatis.dialect;

import org.apache.ibatis.mapping.ParameterMapping;
import org.apache.ibatis.session.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * 达梦 DM8 方言。
 * 分页/upsert 复用 Oracle 风格实现（DM 支持 ROWNUM、DUAL、MERGE INTO）；
 * 标识符统一使用达梦双引号并保留原始大小写：
 * 1) 迁移后的表名/列名为小写，双引号小写可精确匹配；
 * 2) DM 存在大量保留字（如 domain、model、comment），统一引用可避免生成 SQL 语法错误；
 * 3) 实体上遗留的 MySQL 反引号会转换为达梦双引号。
 */
public class DmDialect extends OracleDialect {

    /**
     * 达梦分页：不能沿用 OracleDialect 的 page.recordEnd 参数。
     * Page.recordEnd 依赖查询结果 data 的 size，执行 SQL 前 data 恒为 null，
     * 会得到 ROWNUM <= 0，导致分页列表恒为空。这里改为 pageSize + recordStart 计算上界。
     */
    @Override
    public List<ParameterMapping> getPageParameterMapping(Configuration configuration, List<ParameterMapping> source) {
        List<ParameterMapping> result = new ArrayList<ParameterMapping>(source);
        result.add(new ParameterMapping.Builder(configuration, "page.pageSize", Integer.TYPE).build());
        result.add(new ParameterMapping.Builder(configuration, "page.recordStart", Integer.TYPE).build());
        result.add(new ParameterMapping.Builder(configuration, "page.recordStart", Integer.TYPE).build());
        return result;
    }

    @Override
    public String getPageSql(String sql) {
        return "SELECT * FROM ( "
                + "SELECT PAGE_TABLE_SOURCE.*,ROWNUM ROW_ID FROM ( "
                + sql
                + " ) PAGE_TABLE_SOURCE WHERE ROWNUM <= ? + ? "
                + " ) WHERE ROW_ID > ? ";
    }

    @Override
    public String getQuotedColumn(String column) {
        if (column == null) {
            return null;
        }
        String value = column.trim();
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            return value;
        }
        if (value.length() >= 2 && value.startsWith("`") && value.endsWith("`")) {
            value = value.substring(1, value.length() - 1);
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    @Override
    public String getDatabaseId() {
        return "dm";
    }
}
