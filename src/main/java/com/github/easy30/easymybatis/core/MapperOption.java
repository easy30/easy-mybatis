package com.github.easy30.easymybatis.core;

import lombok.Getter;

@Getter
public class MapperOption {
    protected String table;
    protected boolean  ignoreQueryAnnotation;
    protected Boolean queryEmptyStringParam;

    @Override
    public String toString(){
        return Json.toJson(this);
    }

}
