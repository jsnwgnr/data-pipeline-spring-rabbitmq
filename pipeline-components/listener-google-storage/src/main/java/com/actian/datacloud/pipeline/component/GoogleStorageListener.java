package com.actian.datacloud.pipeline.component;

import com.actian.datacloud.pipeline.metadata.PipelineUriBuilder;
import com.actian.datacloud.pipeline.metadata.PipelineUtils;
import org.apache.camel.Exchange;
import org.apache.camel.Message;
import org.apache.camel.Processor;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.google.storage.GoogleCloudStorageConstants;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class GoogleStorageListener extends RouteBuilder {

    @Autowired
    GoogleStorageListenerConfig component;

    @Override
    public void configure() throws Exception {
                
        String fromUri = buildFromUri();
        
        String toUri = PipelineUriBuilder.toPipelineUri(component);
        
        log.info("{}[{}] [{}, {}]", component.clazz(), component.urn(), fromUri, toUri);
        
        from(fromUri).routeId(component.urn())
            .log("Input: " + simple("${headers}"))
            .process(exchange -> {
                String filename = exchange.getIn().getHeader(GoogleCloudStorageConstants.OBJECT_NAME, String.class);
                Long filesize = exchange.getIn().getHeader(GoogleCloudStorageConstants.CONTENT_LENGTH, Long.class);
                exchange.getIn().setHeader(PipelineUtils.SOURCE, component.sourceBucketName() + "/" + filename);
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
        String uri = "google-storage://" + component.sourceBucketName();

        uri = uri + "?serviceAccountKey=file:" + component.serviceAccountKey();

        uri += "&deleteAfterRead=true";
        
        if (org.springframework.util.StringUtils.hasLength(component.includePattern())) {
            uri += "&filter=" + component.includePattern();
        }

        uri += "&storageLocation=" + component.sourceBucketRegion().toUpperCase();

        // Backoff settings. Default delay is 500ms
        uri += "&backoffMultiplier=6&backoffErrorThreshold=5&backoffIdleThreshold=5";
        return uri;
    }
    
    private Processor deleteSource() {
        return (Exchange exchange) -> {
            Message delete = exchange.getMessage();
            String[] sourceParts = StringUtils.split(delete.getHeader("source", String.class), "/", 2);
            delete.removeHeaders("*");
            delete.setHeader(GoogleCloudStorageConstants.BUCKET_NAME, sourceParts[0]);
            delete.setHeader(GoogleCloudStorageConstants.OBJECT_NAME, sourceParts[1]);
            delete.setHeader(GoogleCloudStorageConstants.OPERATION, "deleteObject");
        };
    }
}
