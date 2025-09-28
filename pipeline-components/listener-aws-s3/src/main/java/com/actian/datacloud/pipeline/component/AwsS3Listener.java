package com.actian.datacloud.pipeline.component;

import com.actian.datacloud.pipeline.metadata.PipelineUriBuilder;
import com.actian.datacloud.pipeline.metadata.PipelineUtils;
import org.apache.camel.Exchange;
import org.apache.camel.Message;
import org.apache.camel.Processor;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.aws2.s3.AWS2S3Constants;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AwsS3Listener extends RouteBuilder {

    @Autowired
    AwsS3ListenerConfig component;

    @Override
    public void configure() throws Exception {
                
        String fromUri = buildFromUri();
        
        String toUri = PipelineUriBuilder.toPipelineUri(component);
        
        log.info("{}[{}] [{}, {}]", component.clazz(), component.urn(), fromUri, toUri);
        
        from(fromUri).routeId(component.urn())
            .log("Input: " + simple("${headers}"))
            .process(exchange -> {
                String filename = exchange.getIn().getHeader(AWS2S3Constants.KEY, String.class);
                Long filesize = exchange.getIn().getHeader(AWS2S3Constants.CONTENT_LENGTH, Long.class);
                exchange.getIn().setHeader(PipelineUtils.SOURCE, component.sourceDirectory() + "/" + filename);
                exchange.getIn().setHeader(PipelineUtils.SIZE, filesize);
                PipelineUtils.preProcess(exchange, component);
                PipelineUtils.postProcess(exchange, null);
            })
            .log("Output: " + simple("${headers}"))
            .to(toUri)
            .process(deleteSource())
            .log("Delete: " + simple("${headers}"))
            .to(fromUri);
    }

    protected String buildFromUri() {
        String uri = "aws2-s3://" + component.sourceBucketName();

        uri = uri + "?accessKey=RAW(" + component.accessKey() + ")&secretKey=RAW(" + component.accessSecret() + ")";

        uri += "&region=" + component.sourceBucketRegion();
        
        if (StringUtils.isNotBlank(component.sourceFilePrefix())) {
            uri += "&prefix=" + component.sourceFilePrefix();
        }

        // Backoff settings. Default delay is 500ms
        uri += "&maxMessagesPerPoll=1&backoffMultiplier=6&backoffErrorThreshold=5&backoffIdleThreshold=5";
        return uri;
    }
    
    private Processor deleteSource() {
        return (Exchange exchange) -> {
            Message delete = exchange.getMessage();
            String[] sourceParts = StringUtils.split(delete.getHeader("source", String.class), "/", 2);
            delete.removeHeaders("*");
            delete.setHeader(AWS2S3Constants.BUCKET_NAME, sourceParts[0]);
            delete.setHeader(AWS2S3Constants.KEY, sourceParts[1]);
            delete.setHeader(AWS2S3Constants.S3_OPERATION, "deleteObject");
        };
    }
}
