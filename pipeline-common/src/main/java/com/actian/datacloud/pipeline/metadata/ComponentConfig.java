package com.actian.datacloud.pipeline.metadata;

import org.apache.commons.lang3.StringUtils;

public interface ComponentConfig {
    
    String urn();
    
    String routeTo();
    
    default String clazz() {
        return StringUtils.substringBefore(getClass().getSimpleName(), "Config");
    }
}