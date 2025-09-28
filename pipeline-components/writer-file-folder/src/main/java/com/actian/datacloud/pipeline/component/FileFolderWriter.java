package com.actian.datacloud.pipeline.component;

import com.actian.datacloud.pipeline.metadata.PipelineUriBuilder;
import com.actian.datacloud.pipeline.metadata.PipelineUtils;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class FileFolderWriter extends RouteBuilder {

    @Autowired
    FileFolderWriterConfig component;

    @Override
    public void configure() throws Exception {

        String fromUri = PipelineUriBuilder.fromPipelineUri(component);
        
        String toUri = buildToUri();
        
        log.info("{}[{}] [{}, {}]", component.clazz(), component.urn(), fromUri, toUri);

        from(fromUri).routeId(component.urn())
            //PRE
            .process(exchange -> {
                PipelineUtils.preProcess(exchange, component);
            })
            .log("Input: " + simple("${headers}").convertToString())
            .process(exchange -> {
                String operationId = UUID.randomUUID().toString();
                String sourceFile = exchange.getIn().getHeader(PipelineUtils.SOURCE, String.class);
                if (StringUtils.isBlank(sourceFile)) {
                    sourceFile = operationId;
                }
                if (StringUtils.isBlank(FilenameUtils.getExtension(sourceFile))) {
                    sourceFile += component.defaultExtension();
                }
                String targetFile;
                if (component.includeSourcePath()) {
                    //FilenameUtils.getPath returns closing separator
                    targetFile = FilenameUtils.getPath(sourceFile) + FilenameUtils.getName(sourceFile); 
                } else {
                    targetFile = FilenameUtils.getName(sourceFile);
                }
                if (!component.overwriteExisting() && Files.exists(Paths.get(component.targetDirectory(), targetFile))) {
                    String extension = "." + FilenameUtils.getExtension(targetFile);
                    targetFile = StringUtils.replace(targetFile, extension, String.format("_%s%s", operationId, extension));
                }
                PipelineUtils.postProcess(exchange, null);
                exchange.getMessage().setHeader(Exchange.FILE_NAME, FilenameUtils.separatorsToUnix(targetFile));
            })
            .log("Output: " + component.targetDirectory() + "/${header.CamelFileName} [${header.size}]")
            .to(toUri);
    }

    protected String buildToUri() {
        String directory = component.targetDirectory();
        
        String uri = "file://" + directory;
        
        return uri;
    }
}
