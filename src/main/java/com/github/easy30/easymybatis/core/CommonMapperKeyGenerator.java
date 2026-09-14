package com.github.easy30.easymybatis.core;

import com.github.easy30.easymybatis.CommonProvider;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.executor.keygen.Jdbc3KeyGenerator;
import org.apache.ibatis.mapping.MappedStatement;

import java.sql.Statement;
import java.util.Map;

/**
 *  非实体类的Map插入时候,动态指定id
 */
public class CommonMapperKeyGenerator extends Jdbc3KeyGenerator {
    public static final Jdbc3KeyGenerator INSTANCE = new CommonMapperKeyGenerator();
    @Override
    public void processAfter(Executor executor, MappedStatement ms, Statement stmt, Object parameter) {
        Map<String, Object> options = CommonProvider.getOptions();
        if(options!=null){
           String keyColumns= (String) options.get(CommonProvider.KEY_KEY_COLUMNS);
           if(StringUtils.isNotBlank(keyColumns)){
               MappedStatement.Builder msBuilder = new MappedStatement.Builder(ms.getConfiguration(), ms.getId(), ms.getSqlSource(), ms.getSqlCommandType());
               msBuilder.keyProperty(keyColumns);
               msBuilder.keyColumn(keyColumns);
               ms=msBuilder.build();
           }
        }

        super.processAfter(executor,ms, stmt, parameter);
    }
}
