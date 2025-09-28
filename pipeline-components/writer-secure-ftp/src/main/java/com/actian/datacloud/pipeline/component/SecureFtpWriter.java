package com.actian.datacloud.pipeline.component;

import com.actian.datacloud.pipeline.metadata.PipelineUriBuilder;
import com.actian.datacloud.pipeline.metadata.PipelineUtils;
import java.util.UUID;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SecureFtpWriter extends RouteBuilder {

    @Autowired
    SecureFtpWriterConfig component;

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
                PipelineUtils.postProcess(exchange, null);
                exchange.getMessage().setHeader(Exchange.FILE_NAME, FilenameUtils.separatorsToUnix(targetFile));
            })
            .log("Target: " + component.targetDirectory() + "/${header.CamelFileName} [${header.size}]")
            .to(toUri)
            .log("Output: " + "${headers}");
    }

    protected String buildToUri() {
        String protocol = StringUtils.lowerCase(component.protocol());
        String directory = FilenameUtils.normalizeNoEndSeparator(component.targetDirectory(), true);
        String username = component.username();
        String password = component.password();
        String chmod = component.chmod();
        
        String baseUri = StringUtils.replace(String.format("%s:%s:%d/%s?", protocol, component.host(), component.port(), directory), "//", "/");
        
        String fullUri = String.format("%sbinary=true&passiveMode=true&username=%s&password=%s&chmod=%s", baseUri, username, password, chmod, chmod);
        
        switch(protocol) {
            case "sftp":
                return String.format("%s&useUserKnownHostsFile=false&chmodDirectory=%s", fullUri, chmod);
            case "ftps":
            case "ftp":
                return fullUri;
            default: 
                throw new IllegalArgumentException("Unsupported protocol: " + protocol);
        }
    }
}
