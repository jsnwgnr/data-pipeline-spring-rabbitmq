package com.actian.datacloud.pipeline.component;

import com.actian.datacloud.pipeline.metadata.TargetConfig;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Accessors(fluent = true)
@Getter @Setter
@Configuration
public class FileFolderWriterConfig implements TargetConfig {

    @Value("${component.urn}")
    String urn;
    
    @Value("${target.file.targetDirectory}")
    String targetDirectory;
    @Value("${target.file.defaultExtension:.dat}")
    String defaultExtension;
    @Value("${target.file.includeSourcePath:false}")
    boolean includeSourcePath;
    @Value("${target.file.overwriteExisting:false}")
    boolean overwriteExisting;
}
