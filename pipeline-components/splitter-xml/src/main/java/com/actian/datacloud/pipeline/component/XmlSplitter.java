package com.actian.datacloud.pipeline.component;

import com.actian.datacloud.pipeline.metadata.PipelineUriBuilder;
import com.actian.datacloud.pipeline.metadata.PipelineUtils;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class XmlSplitter extends RouteBuilder {

    @Autowired
    XmlSplitterConfig component;

    @Override
    public void configure() throws Exception {
        
        String fromUri = PipelineUriBuilder.fromPipelineUri(component);
        
        String toUri = PipelineUriBuilder.toPipelineUri(component);
        
        log.info("{}[{}] [{}, {}]", component.clazz(), component.urn(), fromUri, toUri);

        from(fromUri).routeId(component.urn())
            //PRE
            .process(exchange -> {
                PipelineUtils.preProcess(exchange, component);
            })
            //SPLIT
            .split().tokenizeXML(component.childNode(), component.inheritNsFromNode()).streaming()
            //POST
            .process(exchange -> {
                String body = exchange.getIn().getBody(String.class);
                PipelineUtils.postProcess(exchange, body);
            })
            .log("Output: " + simple("${headers}").convertToString())
            .to(toUri);
    }
}
