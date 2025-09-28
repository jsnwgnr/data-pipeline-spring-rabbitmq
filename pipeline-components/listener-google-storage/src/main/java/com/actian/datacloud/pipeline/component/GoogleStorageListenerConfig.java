package com.actian.datacloud.pipeline.component;

import com.actian.datacloud.pipeline.metadata.SourceConfig;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Accessors(fluent = true)
@Getter @Setter
@Configuration
public class GoogleStorageListenerConfig implements SourceConfig {

    @Value("${component.urn}")
    String urn;
    @Value("${component.routeTo}")
    String routeTo;
    
    @Value("${source.google.storage.serviceAccountKey}")
    String serviceAccountKey;
    @Value("${source.google.storage.sourceBucketName}")
    String sourceBucketName;
    @Value("${source.google.storage.sourceBucketRegion}")
    String sourceBucketRegion;
    @Value("${source.google.storage.includePattern}")
    String includePattern;
}
