package com.github.easy30.easymybatis.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * query sql condition.
 * 支持按 databaseId 选择不同 SQL（与 MyBatis databaseId 同值：mysql/dm/oracle/sqlserver...）；
 * databaseId 为空表示所有数据库通用的默认表达式。
 */
@Repeatable(QueryExps.class)
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface QueryExp {

    /**
     * mybatis sql such as "name = #{name} "
     * @return
     */
    String[] value() default "";

    /**
     * 数据库标识，与 MyBatis databaseId 一致：mysql / dm / oracle / sqlserver ...
     * 为空表示通用默认（匹配不到当前库时回退到它）。
     */
    String databaseId() default "";

    /**
     *
     * @return
     */
    boolean ignore() default false;

}
