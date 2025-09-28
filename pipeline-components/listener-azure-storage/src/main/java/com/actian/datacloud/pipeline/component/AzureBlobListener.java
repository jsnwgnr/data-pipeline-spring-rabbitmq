package com.actian.datacloud.pipeline.component;

import com.actian.datacloud.pipeline.metadata.PipelineUriBuilder;
import com.actian.datacloud.pipeline.metadata.PipelineUtils;
import org.apache.camel.Exchange;
import org.apache.camel.Message;
import org.apache.camel.Processor;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.azure.storage.blob.BlobConstants;
import org.apache.camel.component.azure.storage.blob.BlobOperationsDefinition;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AzureBlobListener extends RouteBuilder {

    @Autowired
    AzureBlobListenerConfig component;

    @Override
    public void configure() throws Exception {
                
        String fromUri = buildFromUri();
        
        String toUri = PipelineUriBuilder.toPipelineUri(component);
        
        log.info("{}[{}] [{}, {}]", component.clazz(), component.urn(), fromUri, toUri);
        
        from(fromUri).routeId(component.urn())
            .log("Input: " + simple("${headers}"))
            .process(exchange -> {
                String filename = exchange.getIn().getHeader(BlobConstants.BLOB_NAME, String.class);
                Long filesize = exchange.getIn().getHeader(BlobConstants.BLOB_SIZE, Long.class);
                exchange.getIn().setHeader(PipelineUtils.SOURCE, component.storageAccountName() + "/" + component.sourceContainerName() + "/" + filename);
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
        String uri = "azure-storage-blob://" + component.storageAccountName() + "/" + component.sourceContainerName();

        uri += "?credentialType=SHARED_ACCOUNT_KEY&accessKey=RAW(" + component.accessKey() + ")";
        
        if (StringUtils.isNotBlank(component.includePattern())) {
            uri += "&regex="+ component.includePattern();
        } else if (StringUtils.isNotBlank(component.sourceFilePrefix())) {
            uri += "&prefix="+ component.sourceFilePrefix();
        }

        // Backoff settings. Default delay is 500ms
        uri += "&backoffMultiplier=6&backoffErrorThreshold=5&backoffIdleThreshold=5";
        return uri;
    }
    
    private Processor deleteSource() {
        return (Exchange exchange) -> {
            Message delete = exchange.getMessage();
            String blobName = StringUtils.substringAfter(delete.getHeader("source", String.class), component.storageAccountName() + "/" + component.sourceContainerName() + "/" );
            delete.removeHeaders("*");
            delete.setHeader(BlobConstants.BLOB_NAME, blobName);
            delete.setHeader(BlobConstants.BLOB_OPERATION, BlobOperationsDefinition.deleteBlob);
        };
    }
}
