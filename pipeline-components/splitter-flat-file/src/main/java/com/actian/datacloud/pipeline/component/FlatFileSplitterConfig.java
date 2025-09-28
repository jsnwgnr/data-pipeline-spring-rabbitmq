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
public class FlatFileSplitterConfig implements RouterConfig {

    @Value("${component.urn}")
    String urn;
    @Value("${component.routeTo}")
    String routeTo;
    
    @Value("${splitter.batchSize}")
    int batchSize;
    @Value("${splitter.header}")
    boolean header;
}
