package com.actian.datacloud.pipeline.component;

import com.actian.datacloud.pipeline.metadata.SourceConfig;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Accessors(fluent = true)
@Getter @Setter
@Configuration
public class AwsS3ListenerConfig implements SourceConfig {

    @Value("${component.urn}")
    String urn;
    @Value("${component.routeTo}")
    String routeTo;
    
    @Value("${source.aws.s3.accessKey}")
    String accessKey;
    @Value("${source.aws.s3.accessSecret}")
    String accessSecret;
    @Value("${source.aws.s3.sourceBucketName}")
    String sourceBucketName;
    @Value("${source.aws.s3.sourceBucketRegion}")
    String sourceBucketRegion;
    @Value("${source.aws.s3.sourceFilePrefix}")
    String sourceFilePrefix;
    
    public String sourceDirectory() {
        return sourceBucketName + (StringUtils.isNotBlank(sourceFilePrefix) ? "/" + sourceFilePrefix : "");
    }
}
