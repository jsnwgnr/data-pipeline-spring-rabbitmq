package com.actian.datacloud.pipeline.component;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import com.actian.datacloud.pipeline.metadata.RouterConfig;

@Accessors(fluent = true)
@Getter @Setter
@Configuration
public class JsonAggregatorConfig implements RouterConfig {

    @Value("${component.urn}")
    String urn;
    @Value("${component.routeTo}")
    String routeTo;
    
    @Value("${aggregator.completionSize:50}")
    int completionSize;
    @Value("${aggregator.completionTimeout:1000}")
    long completionTimeout;
    
    @Value("${aggregator.json.parentNode:}")
    String parentNode;
    @Value("${aggregator.json.prettyPrint:false}")
    boolean prettyPrint;
}
