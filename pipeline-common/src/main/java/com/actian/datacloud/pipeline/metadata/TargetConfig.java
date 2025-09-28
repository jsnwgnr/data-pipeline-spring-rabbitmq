package com.actian.datacloud.pipeline.metadata;

public interface TargetConfig extends ComponentConfig {
    
    @Override
    default String routeTo() {
        return null;
    }
}