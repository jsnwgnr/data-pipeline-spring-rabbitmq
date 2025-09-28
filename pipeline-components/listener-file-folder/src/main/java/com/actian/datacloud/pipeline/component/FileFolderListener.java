package com.actian.datacloud.pipeline.component;

import com.actian.datacloud.pipeline.metadata.PipelineUriBuilder;
import com.actian.datacloud.pipeline.metadata.PipelineUtils;
import org.apache.camel.builder.RouteBuilder;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class FileFolderListener extends RouteBuilder {

    @Autowired
    FileFolderListenerConfig component;

    @Override
    public void configure() throws Exception {

        String fromUri = buildFromUri();
        
        String toUri = PipelineUriBuilder.toPipelineUri(component);
        
        log.info("{}[{}] [{}, {}]", component.clazz(), component.urn(), fromUri, toUri);

        from(fromUri).routeId(component.urn())
            .log("Input: " + component.sourceDirectory() + "/${header.CamelFileNameOnly} [${header.CamelFileLength}]")
            .process(exchange -> {
                String filename = exchange.getIn().getHeader("CamelFileNameOnly", String.class);
                Long filesize = exchange.getIn().getHeader("CamelFileLength", Long.class);
                exchange.getIn().setHeader(PipelineUtils.SOURCE, component.sourceDirectory() + "/" + filename);
                exchange.getIn().setHeader(PipelineUtils.SIZE, filesize);
                PipelineUtils.preProcess(exchange, component);
                PipelineUtils.postProcess(exchange, null);
            })
            .log("Output: " + simple("${headers}").convertToString())
            .to(toUri);
    }

    protected String buildFromUri() {
        String directory = component.sourceDirectory();
        
        String uri = "file://" + directory;

        uri += "?delete=true";

        // searches for changes to files in all subdirectories
        if (component.recursive()) {
            uri += "&recursive=true";
            // used in conjunction with recursive, removes any subdirectories from the path of file (just the file name remains)
            uri += "&flatten=" + component.flattenDirectories();
        }

        // adds files if the file name matches the regular expression pattern you specify in the space provided
        if (StringUtils.isNotBlank(component.includePattern())) {
            uri += "&include=" + component.includePattern();
        }

        // excludes files if the file name matches the regular expression pattern you specify in the space provided
        if (StringUtils.isNotBlank(component.excludePattern())) {
            uri += "&exclude=" + component.excludePattern();
        }
        
        return uri;
    }
}
