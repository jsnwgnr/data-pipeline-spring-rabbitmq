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
public class SecureFtpWriterConfig implements TargetConfig {

    @Value("${component.urn}")
    String urn;
    
    @Value("${target.file.protocol:sftp}")
    String protocol;
    @Value("${target.file.host}")
    String host;
    @Value("${target.file.port:22}")
    int port;
    @Value("${target.file.username}")
    String username;
    @Value("${target.file.password}")
    String password;
    @Value("${target.file.targetDirectory}")
    String targetDirectory;
    @Value("${target.file.defaultExtension:.dat}")
    String defaultExtension;
    @Value("${target.file.includeSourcePath:false}")
    boolean includeSourcePath;
    @Value("${target.file.chmod:775}")
    String chmod;
}
