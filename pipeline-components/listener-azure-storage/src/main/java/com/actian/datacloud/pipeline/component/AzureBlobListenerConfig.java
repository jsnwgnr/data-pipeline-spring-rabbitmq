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
public class AzureBlobListenerConfig implements SourceConfig {

    @Value("${component.urn}")
    String urn;
    @Value("${component.routeTo}")
    String routeTo;
    
    @Value("${source.azure.blob.accesskey}")
    String accessKey;
    @Value("${source.azure.blob.storageAccountName}")
    String storageAccountName;
    @Value("${source.azure.blob.sourceContainerName}")
    String sourceContainerName;
    @Value("${source.azure.blob.sourceFilePrefix}")
    String sourceFilePrefix;
    @Value("${source.azure.blob.includePattern}")
    String includePattern;
}
