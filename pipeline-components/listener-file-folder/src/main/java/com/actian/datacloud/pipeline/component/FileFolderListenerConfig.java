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
public class FileFolderListenerConfig implements SourceConfig {

    @Value("${component.urn}")
    String urn;
    @Value("${component.routeTo}")
    String routeTo;
    
    @Value("${source.file.sourceDirectory}")
    String sourceDirectory;
    @Value("${source.file.includePattern:}")
    String includePattern;
    @Value("${source.file.excludePattern:}")
    String excludePattern; 
    @Value("${source.file.recursive:false}")
    boolean recursive;
    @Value("${source.file.flattenDirectories:false}")
    boolean flattenDirectories;
}
