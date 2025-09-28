package com.actian.datacloud.pipeline.component;

import com.actian.datacloud.pipeline.metadata.PipelineUriBuilder;
import com.actian.datacloud.pipeline.metadata.PipelineUtils;
import org.apache.camel.Message;
import org.apache.camel.builder.RouteBuilder;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class FlatFileSplitter extends RouteBuilder {

    @Autowired
    FlatFileSplitterConfig component;

    @Override
    public void configure() throws Exception {
        
        String fromUri = PipelineUriBuilder.fromPipelineUri(component);
        
        String toUri = PipelineUriBuilder.toPipelineUri(component);
        
        log.info("{}[{}] [{}, {}]", component.clazz(), component.urn(), fromUri, toUri);

        from(fromUri).routeId(component.urn())
            //PRE
            .process(exchange -> {
                Message out = PipelineUtils.preProcess(exchange, component);
                if (component.header()) out.setHeader("source.header", StringUtils.substringBefore(out.getBody(String.class), "\n"));
            })
            //SPLIT
            .split().tokenize("\\R", true, component.batchSize(), component.header()).streaming()
            //POST
            .process(exchange -> {
                String body = exchange.getIn().getBody(String.class);
                PipelineUtils.postProcess(exchange, body);
            })
            .log("Output: " + simple("${headers}"))
            .to(toUri);
    }
}
